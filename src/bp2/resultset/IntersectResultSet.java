package bp2.resultset;

import bp2.query.ResultSet;
import bp2.table.Row;

public class IntersectResultSet implements ResultSet {
	private final ResultSet rs1;
    private final ResultSet rs2;
    private Row next1;
    private Row next2;
    private Row nextCommon;

    public IntersectResultSet(ResultSet rs1, ResultSet rs2) {
        this.rs1 = rs1;
        this.rs2 = rs2;
        this.next1 = rs1.hasNext() ? rs1.next() : null;
        this.next2 = rs2.hasNext() ? rs2.next() : null;
        advance();
    }

    private void advance() {
        nextCommon = null;
        while (next1 != null && next2 != null) {
            int cmp = ((Integer) next1.getRownum()).compareTo((Integer) next2.getRownum());
            if (cmp == 0) {
                nextCommon = next1; // or next2, they’re equal
                next1 = rs1.hasNext() ? rs1.next() : null;
                next2 = rs2.hasNext() ? rs2.next() : null;
                return;
            } 
            else 
            if (cmp < 0) {
                next1 = rs1.hasNext() ? rs1.next() : null;
            } 
            else {
                next2 = rs2.hasNext() ? rs2.next() : null;
            }
        }
    }

    @Override
    public boolean hasNext() {
        return nextCommon != null;
    }

    @Override
    public Row next() {
        if (!hasNext()) 
        	throw new java.util.NoSuchElementException();
        
        Row res = nextCommon;
        advance();
        return res;
    }
}