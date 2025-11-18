package bp2.query;

import bp2.table.Row;

public interface ResultSet {
	public boolean hasNext();	
	public Row next();
}
