package bp2.index;

import java.io.Serializable;
import java.util.Objects;

public class Item<T extends Comparable<T>> implements Comparable<Item<T>>, Serializable {
	private static final long serialVersionUID = 1L;
	
	T key;
	int rownum;
	boolean deleted;
		
	public Item() {
		super();
		this.deleted = false;
	}

	public Item(T key, int rownum) {
		super();
		this.key = key;
		this.rownum = rownum;
		this.deleted = false;
	}

	public T getKey() {
		return key;
	}
	
	public void setKey(T key) {
		this.key = key;
	}
	
	public int getRownum() {
		return rownum;
	}
	
	public void setRownum(int rownum) {
		this.rownum = rownum;
	}
	
	public boolean isDeleted() {
		return deleted;
	}
	
	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}
	
    @Override
    public boolean equals(Object o) {
    	// same reference
        if(this == o) 
        	return true;  
        
        // not same type
        if(!(o instanceof Item<?> other)) 
        	return false; 

        return rownum == other.rownum && Objects.equals(key, other.key);
    }

	@Override
    public int compareTo(Item<T> other) {
        // first by key
        int cmp = this.key.compareTo(other.key);
        if(cmp != 0)
        	return cmp;
        
        // then by rownum
        return Integer.compare(this.rownum, other.rownum);
    }
	
    @Override
    public int hashCode() {
        return Objects.hash(key, rownum);
    }

    @Override
    public String toString() {
    	if(deleted)
    		return "Item [key=" + key + ", rownum=" + rownum + ", deleted=" + deleted + "]";
		return "Item [key=" + key + ", rownum=" + rownum + "]";
    }
}