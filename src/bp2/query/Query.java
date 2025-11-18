package bp2.query;

import bp2.resultset.FullScanResultSet;
import bp2.resultset.IndexedResultSet;
import bp2.table.FactTable;
import bp2.table.Row;

public class Query {	
	@SuppressWarnings("rawtypes")
	public static ResultSet execute(FactTable table, Filter filter, boolean withIndexes) {
		if(withIndexes)
			return new IndexedResultSet<>(table, filter);
		
		return new FullScanResultSet(table, filter);
	}

	public static int count(FactTable table, Filter filter, boolean withIndexes) {
		ResultSet resultSet = execute(table, filter, withIndexes);
		int n = 0;
		while(resultSet.hasNext())  {
			resultSet.next();
			n++;
		}
		return n;
	}
	
	public static Object sum(FactTable table, String column, Filter filter, boolean withIndexes) throws Exception {
		ResultSet resultSet = execute(table, filter, withIndexes);
		
		Double s = null;
				
		int index = table.getColumnIndex(column);
		while(resultSet.hasNext())  {
			Row row = resultSet.next();
			Double s_i = row.get(index, Double.class);
			if(s == null)
				s = s_i;
			else
			if(s_i != null)
				s += s_i;
		}
		
		switch(table.getColumn(column).getDataType()) {
		case INTEGER:
			return s.intValue();
		case DECIMAL:
			return s;
		default:
			return null;
		}
	}

	public static Object min(FactTable table, String column, Filter filter, boolean withIndexes) throws Exception {
		ResultSet resultSet = execute(table, filter, withIndexes);
		
		Double s = null;
		
		int index = table.getColumnIndex(column);
		while(resultSet.hasNext())  {
			Row row = resultSet.next();
			Double s_i = row.get(index, Double.class);
			if(s == null)
				s = s_i;
			else
			if(s_i != null && s_i < s)
				s = s_i;
		}

		if(s == null)
			return null;
		
		switch(table.getColumn(column).getDataType()) {
		case INTEGER:
			return s.intValue();
		case DECIMAL:
			return s;
		default:
			return null;
		}
	}

	public static Object max(FactTable table, String column, Filter filter, boolean withIndexes) throws Exception {
		ResultSet resultSet = execute(table, filter, withIndexes);
		
		Double s = null;
		
		int index = table.getColumnIndex(column);		
		while(resultSet.hasNext())  {
			Row row = resultSet.next();
			Double s_i = row.get(index, Double.class);
			if(s == null)
				s = s_i;
			else
			if(s_i != null && s_i > s)
				s = s_i;
		}
		
		switch(table.getColumn(column).getDataType()) {
		case INTEGER:
			return s.intValue();
		case DECIMAL:
			return s;
		default:
			return null;
		}
	}

	public static Object avg(FactTable table, String column, Filter filter, boolean withIndexes) {
		ResultSet resultSet = execute(table, filter, withIndexes);
		double sum = 0.0;
		int n = 0;
		int index = table.getColumnIndex(column);
		while(resultSet.hasNext())  {
			Row row = resultSet.next();
			sum += row.get(index, Double.class);
			n++;
		}
		// prevent division by zero
		if(n == 0)
			return null;
		return sum/n;
	}

}
