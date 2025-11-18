package bp2.index;

import java.util.HashMap;
import java.util.Iterator;

import bp2.table.FactTable;
import bp2.table.Row;

public class PrimaryKey<T extends Comparable<T>> implements Index {
	FactTable table;
	int columnIndex;
	HashMap<Object, Integer> map;
	
	public PrimaryKey(FactTable table, int columnIndex) {
		super();
		this.table = table;
		this.columnIndex = columnIndex;
		this.map = new HashMap<>();
	}

	@Override
	public void put(Object key, int rownum) {
		if(map.containsKey(key))
			throw new RuntimeException("Duplicate key: " + key);
		map.put(key, rownum);
	}

	@Override
	public void delete(Object key, int rownum) {
		// System.err.println("Deleting key <" + key + ", " + rownum + "> from index on " + this.getClass().getSimpleName());
		map.remove(key);		
	}

	@Override
	public int getColumnIndex() {
		return columnIndex;
	}

	@Override
	public int size() {
		return map.size();
	}

	@Override
	public Iterator<Row> find(Object key) {		
		return new Iterator<Row>() {			
			Integer rownum = map.get(key);
			
			@Override
			public Row next() {
		        if(!hasNext()) 
		        	throw new java.util.NoSuchElementException();
				Row row = table.getRow(rownum);
				rownum = null;
				return row;
			}
			
			@Override
			public boolean hasNext() {
				return rownum != null;
			}
		};
	}

	@Override
	public void drop() {
		map.clear();		
	}
}
