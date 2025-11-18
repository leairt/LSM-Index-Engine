package bp2.index;

import java.util.Iterator;

import bp2.table.Row;

public interface Index {
	void put(Object key, int rownum);
	int getColumnIndex();
	int size();
	Iterator<Row> find(Object key);
	void delete(Object key, int rownum);
	void drop();
}
