package bp2.index;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import bp2.table.FactTable;
import bp2.table.Row;

public class BPlusIndex<T extends Comparable<T>> implements Index {
	FactTable table;
	int columnIndex;
	BPlusTree<T> tree;
			
	public BPlusIndex(FactTable table, int columnIndex) {
		super();
		this.table = table;
		this.columnIndex = columnIndex;
		this.tree = new BPlusTree<>(5);
	}

	@SuppressWarnings("unchecked")
	public void put(Object key, int rownum) {
		tree.insert((T) key, rownum);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void delete(Object key, int rownum) {
		tree.delete((T) key, rownum);
	}

	public int size() {
		return tree.size();
	}

	public int getColumnIndex() {
		return columnIndex;
	}
	
	public Iterator<Row> find(Object key) {
        return new Iterator<Row>() {       	
            private int current = 0;
            private List<Item<T>> list = null;

            @Override
            public boolean hasNext() {
            	if(list == null) {
            		list = tree.find((T) key);
            	}
                return current < list.size();
            }

			@Override
            public Row next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                Item<?> item = list.get(current++);
                Row result = table.getRow(item.getRownum());
                return result;
            }
        };		
	}

	public List<Item<T>> getItems() {
		return tree.items();
	}

	@Override
	public void drop() {
		tree = null;		
	}
}
