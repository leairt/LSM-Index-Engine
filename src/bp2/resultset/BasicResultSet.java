package bp2.resultset;

import java.util.Iterator;

import bp2.query.ResultSet;
import bp2.table.Row;

public class BasicResultSet implements ResultSet {	
	Iterator<Row> it;
	Row nextRow;

	public BasicResultSet(Iterator<Row> it) {
		this.it = it;		
		this.nextRow = null;
	}

	public boolean hasNext() {
		while(nextRow == null && it.hasNext()) {
			 Row candidate = it.next();
	         if(candidate.isDeleted())
	        	 continue;
	         nextRow = candidate;
		}
		return nextRow != null;
	}
	
	public Row next() {
        if (!hasNext()) 
        	throw new java.util.NoSuchElementException();
        Row row = nextRow;
        nextRow = null; // consume it
		return row;
	}
}
