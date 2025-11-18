package bp2.table;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import bp2.index.Index;
import bp2.index.LSMIndex;
import bp2.index.PrimaryKey;
import bp2.model.ColumnType;
import bp2.query.Expression;

public class FactTable implements Iterable<Row> {
	Schema schema;
	List<Row> rows;
	Map<String, Index> indexes;
	 
	public FactTable(Schema schema) {
		super();
		this.schema = schema;
		this.rows = new ArrayList<Row>();
		this.indexes = new HashMap<String,Index>();
				
		// create indexes on DIM columns
		for(Column column: schema.getColumns()) {
			int index = getColumnIndex(column.getName());				
			switch(column.getDataType()) {
			case INTEGER:
				if(column.getColumnType() == ColumnType.ID)
					indexes.put(column.getName(), new PrimaryKey<Integer>(this, index));
				else
				if(column.getColumnType() == ColumnType.DIM)
					indexes.put(column.getName(), new LSMIndex<Integer>(this, index));
				break;
			case DECIMAL:
				if(column.getColumnType() == ColumnType.ID)
					indexes.put(column.getName(), new LSMIndex<Double>(this, index));
				else
				if(column.getColumnType() == ColumnType.DIM)
					indexes.put(column.getName(), new LSMIndex<Double>(this, index));
				break;
			case STRING:
				if(column.getColumnType() == ColumnType.ID)
					indexes.put(column.getName(), new PrimaryKey<String>(this, index));
				else
				if(column.getColumnType() == ColumnType.DIM)
					indexes.put(column.getName(), new LSMIndex<String>(this, index));
				break;
			}
		}
	}
	
	public List<Column> getColumns() {
		return schema.getColumns();
	}

	public void load(InputStream in) throws Exception {
		try(BufferedReader br = new BufferedReader(new InputStreamReader(in))) {			
			for(String line: br.lines().collect(Collectors.toList()))
				add(line);
		}				
	}

	public void executeScript(InputStream in, boolean withIndexes) throws Exception {
		try(BufferedReader br = new BufferedReader(new InputStreamReader(in))) {						
			long t0 = System.currentTimeMillis();
			
			for(String line: br.lines().collect(Collectors.toList())) {
				Expression expression = Expression.parse(line);
				if(expression != null)
					expression.execute(this, withIndexes);
			}
			
			long t1 = System.currentTimeMillis();
			System.out.println("\nTotal script=" + (t1-t0) + "ms");
			System.out.println();		
		}
	}

	public int add(String line) throws Exception {
		String[] s = line.split(",");
		
		List<Object> data = new ArrayList<Object>();
		List<Column> columns = getColumns();
		
		for(int i = 0; i < columns.size(); i++) {
			Column column = columns.get(i);
			switch(column.getDataType()) {
			case STRING:
				data.add(s[i]);
				break;
			case INTEGER:
				data.add(Integer.valueOf(s[i]));
				break;
			case DECIMAL:
				NumberFormat f = NumberFormat.getInstance(Locale.ENGLISH);				
				data.add(Double.valueOf(f.parse(s[i]).doubleValue()));
				break;				
			default:
				data.add(null);
				break;
			}
		}
		
		int rownum = rows.size();
		rows.add(new Row(rownum, data));
		
		// update indexes
		for(String column: indexes.keySet()) {
			Index index = indexes.get(column);
			Object key = data.get(index.getColumnIndex());
			index.put(key, rownum);
		}
		
		return rownum;
	}

	public void delete(int rownum) {
		Row row = getRow(rownum);
		if(row != null) {
			// delete on indexes
			List<Column> columns = getColumns();
			for(Column column : columns) {
				Index index = indexes.get(column.getName());
				if(index != null) {
					Object key = row.get(index.getColumnIndex(), Object.class);
					index.delete(key, rownum);
				}
			}
		
			// delete in table
			row.setDeleted(true);
		}
	}

	public Row getRow(int rownum) {
		return this.rows.get(rownum);
	}

	public Column getColumn(String name) {
		int index = getColumnIndex(name);
		if(index < 0)
			return null;
		return getColumns().get(index);
	}
	
	public int getColumnIndex(String name) {
		List<Column> columns = getColumns();
		for(int i = 0; i < columns.size(); i++) {
			Column column = columns.get(i);
			if(name.equalsIgnoreCase(column.getName()))
				return i;
		}
		return -1;
	}

	public Index getIndex(String name) {
		return indexes.get(name);
	}

	public void dump() {
		System.out.println("Table data: ");
		Iterator<Row> rows = iterator();
		while(rows.hasNext())
			System.out.println("  " + rows.next());
		System.out.println();
	}

	@Override
    public Iterator<Row> iterator() {		
        return new Iterator<Row>() {
    		Row nextRow = null;
    		int current = 0;

            @Override
            public boolean hasNext() {
                while(nextRow == null && current < rows.size()) {
                	Row candidate = rows.get(current++);
                	if(candidate.isDeleted())
   		        	 	continue;
   		         	nextRow = candidate;
                }
                return nextRow != null;
            }

            @Override
            public Row next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
    	        Row row = nextRow;
    	        nextRow = null; // consume it
    			return row;
            }
        };
    }

	public void drop() {
		for(String column: indexes.keySet()) {
			Index index = indexes.get(column);			
			index.drop();
		}		
	}

	public int size() {
		return rows.size();
	}
}
