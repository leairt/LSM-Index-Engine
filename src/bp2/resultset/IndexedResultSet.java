package bp2.resultset;

import bp2.index.Index;
import bp2.model.Operator;
import bp2.query.Condition;
import bp2.query.Filter;
import bp2.query.ResultSet;
import bp2.table.FactTable;
import bp2.table.Row;

public class IndexedResultSet<T> implements ResultSet {

	ResultSet resultSet = null;
	
	public IndexedResultSet(FactTable table, Filter filter) {
		super();
		
		for(Condition<?> condition: filter.getConditions()) {
			// System.out.println(condition);
			
			Index index = table.getIndex(condition.getColumn());
			// ResultSet resultSet1 = new WrappedResultSet(table, index.find(condition.getValue()));
			ResultSet resultSet1;
			
			// process current conditon
			
			String column = condition.getColumn();
			boolean isColumnIndexed = table.getIndex(column) != null; 
			if(isColumnIndexed) {
				resultSet1 = new BasicResultSet(index.find(condition.getValue()));
			}
			else {
				System.err.println("WARN: column " + column + " is not indexed --> using full table scan.");
				resultSet1 = new FullScanResultSet(table, condition);
			}
						
			// combine results with previous result set
			if(condition.getOperand() == null) {
				resultSet = resultSet1;
			}
			else 
			if(condition.getOperand() == Operator.OR) {
				resultSet = merge(resultSet, resultSet1);
			} 			
			else 
			if(condition.getOperand() == Operator.AND) {
				resultSet = intersect(resultSet, resultSet1);				
			} 			
		}
	}

	private void dump(ResultSet resultSet) {
		System.out.println("Dump:");
		while(resultSet.hasNext()) {
			System.out.println("  " + resultSet.next());
		}		
	}

	private ResultSet merge(ResultSet resultSet1, ResultSet resultSet2) {
		return new MergedResultSet(resultSet1, resultSet2);
	}

	private ResultSet intersect(ResultSet resultSet2, ResultSet resultSet1) {
		return new IntersectResultSet(resultSet1, resultSet2);
	}

	@Override
	public boolean hasNext() {
		return resultSet.hasNext();
	}

	@Override
	public Row next() {
        if(!hasNext()) 
        	throw new java.util.NoSuchElementException();

        Row result = resultSet.next();
        //  if(result == null)
        //		System.out.println("Result is null");
        return result;
	}
}
