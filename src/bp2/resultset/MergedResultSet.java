package bp2.resultset;

import bp2.query.ResultSet;
import bp2.table.Row;

public class MergedResultSet implements ResultSet {
    private final ResultSet rs1;
    private final ResultSet rs2;
    private Row next1;
    private Row next2;

    MergedResultSet(ResultSet rs1, ResultSet rs2) {
        this.rs1 = rs1;
        this.rs2 = rs2;
        this.next1 = rs1.hasNext() ? rs1.next() : null;
        this.next2 = rs2.hasNext() ? rs2.next() : null;
    }

    @Override
    public boolean hasNext() {
        return next1 != null || next2 != null;    	
    }

    @Override
    public Row next() {
        if(!hasNext()) 
        	throw new java.util.NoSuchElementException();

        Row result;
        
        if(next1 == null) {
        	result = next2;
            next2 = rs2.hasNext() ? rs2.next() : null;
            return result;
        } 

        if(next2 == null) {
        	result = next1;
            next1 = rs1.hasNext() ? rs1.next() : null;
            return result;
        } 
 
        // Stable merge: prefer rs1 when equal
        if(next1.getRownum() <= next2.getRownum()) {
        	result = next1;
            next1 = rs1.hasNext() ? rs1.next() : null;
        } 
        else {
        	result = next2;
            next2 = rs2.hasNext() ? rs2.next() : null;
        }
        
        return result;
    }
}