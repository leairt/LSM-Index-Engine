package bp2.index;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.stream.Collectors;

public class Segment<T extends Comparable<T>> implements Iterable<Item<T>>, Serializable {
	private static final long serialVersionUID = 1L;
	
	String fn;
	int size;
	// Item<T> items[];
	
	public Segment(String columnName) {
		this.size = 0;
		this.fn = String.format("%s_%06d.seg", columnName, new Random().nextInt(100000));
	}

	public int getSize() {
		return size;
	}

	public String getFileName() {
		return fn;		
	}

	public void clear() throws IOException {
		Files.delete(Path.of(fn));		
	}

	@SuppressWarnings("unchecked")
	public void setItems(List<Item<T>> items) throws Exception {
		setItems(items.toArray(new Item[0]));
	}

	public void setItems(Iterator<Item<T>> it) throws Exception {
		List<Item<T>> items = new ArrayList<>();
		while(it.hasNext()) {
			items.add(it.next());			
		}
		setItems(items);
	} 
	
	private void setItems(Item<T>[] items) throws Exception {
		this.size = items.length;
		
		// save
		try(FileOutputStream fos = new FileOutputStream(fn)) {
			try(ObjectOutputStream oos = new ObjectOutputStream(fos)) {
	            oos.writeObject(items);
	        } 
		}
	}

	private Item<T>[] getItems() throws Exception {
		// load
		try(FileInputStream fis = new FileInputStream(fn)) {
			try(ObjectInputStream ois = new ObjectInputStream(fis)) {
	            Item<T>[] items = (Item<T>[]) ois.readObject();
	            Arrays.sort(items);
	            return items;
	        } 
		}		
	}
		
	private int lowerBound(Item<T>[] items, T key) {
        int low = 0;
        int high = items.length;

        while (low < high) {
            int mid = (low + high) / 2;
            if (items[mid].getKey().compareTo(key) < 0) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return (low < items.length && items[low].getKey().compareTo(key) == 0) ? low : -1;
    }
		
	public Iterator<Item<T>> find(T key) throws Exception {
		final Item<T>[] items = getItems();
		
        return new Iterator<Item<T>>() {
            private int current = lowerBound(items, key);            

            @Override
            public boolean hasNext() {
                return current >= 0 && current < size && items[current].getKey().equals(key);
            }

			@Override
            public Item<T> next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return items[current++];
            }
        };
    }

	@Override
    public Iterator<Item<T>> iterator() {
		try {
			final Item<T>[] items = getItems();
	
			return new Iterator<Item<T>>() {
	            private int current = 0;
	
	            @Override
	            public boolean hasNext() {
	                return current < size;
	            }
	
	            @Override
	            public Item<T> next() {
	                if (!hasNext()) {
	                    throw new NoSuchElementException();
	                }
	                return items[current++];
	            }
			};
		}
		catch(Exception e) {
			throw new RuntimeException(e);
		}
    }
}
