package bp2.resultset;

import java.util.NoSuchElementException;

import bp2.model.Operator;
import bp2.query.Condition;
import bp2.query.Filter;
import bp2.query.FilterBuilder;
import bp2.query.ResultSet;
import bp2.table.FactTable;
import bp2.table.Row;

public class FullScanResultSet<T> implements ResultSet {
	FactTable table;
	ResultSet baseResultSet;
	Filter filter;
	Row nextRow;

    public FullScanResultSet(FactTable table, Filter filter) {
    	this.table = table;
		this.baseResultSet = new BasicResultSet(table.iterator()); 
		this.filter = filter;
		this.nextRow = null;
	}

	public FullScanResultSet(FactTable table, Condition<?> condition) {
		this.table = table;
		this.baseResultSet = new BasicResultSet(table.iterator());		
		this.filter = new FilterBuilder()
				.where(condition.getColumn(), condition.getValue())
				.build();
		this.nextRow = null;
	}

	@Override
    public boolean hasNext() {
        while(nextRow == null && baseResultSet.hasNext()) {
            Row candidate = baseResultSet.next();
            if(matches(candidate))
                nextRow = candidate;
        }
        return nextRow != null;
    }

	@Override
	public Row next() {
		 if(!hasNext()) {
             throw new NoSuchElementException();
         }
         Row result = nextRow;
         nextRow = null; // consume it
         return result;
	}

	private boolean matches(Row row) {
		boolean matches = true;
		for(Condition<?> condition: filter.getConditions()) {
			boolean match = matches(row, condition.getColumn(), condition.getValue());
			if(condition.getOperand() == null) // prvi uslov
				matches = match;
			else
			if(Operator.AND.equals(condition.getOperand()))
				matches &= match;
			else
			if(Operator.OR.equals(condition.getOperand()))
				matches |= match;
		}
		// System.out.println("matches=" + matches);
		return matches;
	}

	private boolean matches(Row row, String name, Comparable<?> value) {
		return value.equals(row.get(table.getColumnIndex(name), value.getClass()));
	}	
}
