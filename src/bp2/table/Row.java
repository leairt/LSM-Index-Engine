package bp2.table;

import java.util.List;
import java.util.NoSuchElementException;

public class Row {
	int rownum;
	List<Object> data;
	boolean deleted;

	public Row(int rownum, List<Object> data) {
		super();
		this.rownum = rownum;
		this.data = data;
		this.deleted = false;
	}
	
	public int getRownum() {
		return rownum;
	}
	
	public boolean isDeleted() {
		return deleted;
	}

	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}

	public <T> T get(int index, Class<T> clazz) {
		if(deleted)
        	throw new java.util.NoSuchElementException();

		Object value = data.get(index);			

		// fix: int u double se na castuje automatski
		if(clazz.isAssignableFrom(Double.class) && value instanceof Integer)
			return clazz.cast(Double.parseDouble(value.toString()));

		// fix: int u string se na castuje automatski
		if(clazz.isAssignableFrom(String.class) && value instanceof Integer)
			return clazz.cast(value.toString());

		// fix: double u string se na castuje automatski
		if(clazz.isAssignableFrom(String.class) && value instanceof Double)
			return clazz.cast(value.toString());

		return clazz.cast(value);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		for(int i = 0; i < data.size(); i++) {
			if(i > 0)
				sb.append(",");
			sb.append(data.get(i));
		}
		return sb.toString();
	}
}