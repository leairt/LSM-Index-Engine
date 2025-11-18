package bp2.index;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import bp2.table.FactTable;
import bp2.table.Row;

public class LSMIndex<T extends Comparable<T>> implements Index  {
	FactTable table;
	int columnIndex;
	
	final int MEMORY_THRESHOLD = 1000;
	
	BPlusIndex<T> memory; 
	List<Segment> segments;
		
	public LSMIndex(FactTable table, int columnIndex) {
		this.table = table;
		this.columnIndex = columnIndex;		
		this.memory = new BPlusIndex<>(table, columnIndex);
		this.segments = new ArrayList<>();
	}
	
	@Override
	public void put(Object key, int rownum) {
		try {
			if(memory.size() >= MEMORY_THRESHOLD)
				save();
			memory.put(key, rownum);		
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}

	@Override
	public void delete(Object key, int rownum) {
		try {
			if(memory.size() >= MEMORY_THRESHOLD)
				save();
			memory.delete(key, rownum);		
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}

	@Override
	public int getColumnIndex() {
		return this.columnIndex;
	}

	@Override
	public int size() {
		int s = memory.size();
		
		for(Segment s_i: this.segments) {
			s += s_i.getSize();
		}
		
		return s;
	}

	@Override
	public Iterator<Row> find(Object key) {
		Iterator<Row> it = memory.find(key);		
		for(Segment s_i: segments) {			
			it = merge(it, find(s_i, key));
		}
		return it;
		// return memory.find(key);
	}

	private void dump(Iterator<Row> it) {
		System.out.println("Dump:");
		while(it.hasNext()) {
			Row row = it.next();
			if(!row.toString().contains(",RS"))
				continue;
			System.out.println("  " + row);
		}		
	}

	private Iterator<Row> find(Segment segment, Object key) {
		try {
			Iterator<Item<T>> it = segment.find((T) key);
			return new Iterator<Row>() {
				@Override
				public boolean hasNext() {
					return it.hasNext();
				}
	
				@Override
				public Row next() {
			        if(!hasNext()) 
			        	throw new java.util.NoSuchElementException();
					Item<?> item = it.next();
					return table.getRow(item.rownum);
				}				
			};
		}
		catch (Exception e) {
			throw new RuntimeException(e.getMessage());
		}
	}

	private Iterator<Row> merge(Iterator<Row> it1, Iterator<Row> it2) {
	    return new Iterator<Row>() {
		    Row next1 = it1.hasNext() ? it1.next() : null;
		    Row next2 = it2.hasNext() ? it2.next() : null;

			@Override
			public boolean hasNext() {
		        return next1 != null || next2 != null;    	
			}

			@Override
			public Row next() {
		        if(!hasNext()) 
		        	throw new java.util.NoSuchElementException();

		        Row result;
		        
		        if(next1 == null) {
		        	result = next2;
		            next2 = it2.hasNext() ? it2.next() : null;
		            return result;
		        } 

		        if(next2 == null) {
		        	result = next1;
		            next1 = it1.hasNext() ? it1.next() : null;
		            return result;
		        } 
		 
		        // Stable merge: prefer rs1 when equal
		        if(next1.getRownum() <= next2.getRownum()) {
		        	result = next1;
		            next1 = it1.hasNext() ? it1.next() : null;
		        } 
		        else {
		        	result = next2;
		            next2 = it2.hasNext() ? it2.next() : null;
		        }
		        
		        return result;
			}			
		};
	}

	private Iterator<Item<T>> mergeItems(Iterator<Item<T>> it1, Iterator<Item<T>> it2) {
	    return new Iterator<Item<T>>() {
	    	Item<T> next1 = it1.hasNext() ? it1.next() : null;
	    	Item<T> next2 = it2.hasNext() ? it2.next() : null;

			@Override
			public boolean hasNext() {
		        return next1 != null || next2 != null;    	
			}

			@Override
			public Item<T> next() {
		        if(!hasNext()) 
		        	throw new java.util.NoSuchElementException();

		        Item<T> result;
		        
		        if(next1 == null) {
		        	result = next2;
		            next2 = it2.hasNext() ? it2.next() : null;
		            return result;
		        } 

		        if(next2 == null) {
		        	result = next1;
		            next1 = it1.hasNext() ? it1.next() : null;
		            return result;
		        } 
		 
		        // Stable merge: prefer rs1 when equal
		        if(next1.compareTo(next2) <= 0) {
		        	result = next1;
		            next1 = it1.hasNext() ? it1.next() : null;
		        } 
		        else {
		        	result = next2;
		            next2 = it2.hasNext() ? it2.next() : null;
		        }
		        
		        return result;
			}			
		};
	}

	private void save() throws Exception {
		// System.err.println("TODO: release memory");
		String columnName = table.getColumns().get(columnIndex).getName();
		Segment<T> s = new Segment<>(columnName);
		s.setItems(this.memory.getItems());

		// dodamo taj segment na početak
		segments.add(0, s);
		compact();
		
		// clean memory 
		this.memory = new BPlusIndex<>(table, columnIndex);
	}

	private void compact() throws Exception {
		String columnName = table.getColumns().get(columnIndex).getName();

		int limit = 1000;
		
		for(int i = 0; i < segments.size() - 1; i++) {
			Segment<T> s_i = segments.get(i);	
			Segment<T> s_j = segments.get(i + 1);

			if(s_i.getSize() + s_j.getSize() < limit) {
				Segment<T> s = new Segment<>(columnName);
				
				s.setItems(mergeItems(s_i.iterator(), s_j.iterator()));
								
				// System.out.println("  merging size=" + s.size);

				// remove j from segment list and delete from file system
				segments.remove(i + 1); 
				s_j.clear(); 
				
				// remove i from segment list and delete from file system
				segments.remove(i); 
				s_i.clear();
				
				segments.add(i, s); // add merged
			}
			limit *= 3;
		}
	}

	@Override
	public void drop() {
		memory.drop();
		try {
			for(Segment s: segments)			
				s.clear();
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}
