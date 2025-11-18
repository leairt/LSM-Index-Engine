package bp2.query;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import bp2.model.Aggregation;
import bp2.model.Command;
import bp2.table.FactTable;
import bp2.table.Row;

public class Expression {
	String statement;
	Command command;
	String selectClause; 	// koristi se samo za query
	String whereClause; 	// koristi se za query i delete
	String row; 			// koristi se samo za add

	public Expression(String statement, Command command) {
		super();
		this.statement = statement;
		this.command = command;
	}

	public String getStatement() {
		return statement;
	}

	public Command getCommand() {
		return command;
	}

	public String getSelectClause() {
		return selectClause;
	}

	public String getWhereClause() {
		return whereClause;
	}
	
	public void setSelectClause(String selectClause) {
		this.selectClause = selectClause;
	}

	public void setWhereClause(String whereClause) {
		this.whereClause = whereClause;
	}
	
	public String getRow() {
		return row;
	}

	public void setRow(String row) {
		this.row = row;
	}

	public static Expression parse(String statement) {
		// System.out.println("Parsing: " + statement);
		
		// empty lines
		{
			if(statement == null || statement.isEmpty())
				return null;
		}

		// comments
		{
			if(statement.startsWith("//") || statement.startsWith("#") || statement.startsWith("--"))
				return null;
		}

		// queries
		// primer 1: query * where country="RS"
		// primer 2: query min(elevation),max(elevation) where country="RS" or country="HR"
		{
			String regex = "^query\\s+(?<selectClause>.+?)\\s+where\\s+(?<whereClause>.+)$";
			Pattern pattern = Pattern.compile(regex);
			Matcher matcher = pattern.matcher(statement);			
			if (matcher.matches()) {
				Expression query = new Expression(statement, Command.QUERY);
				query.setSelectClause(matcher.group("selectClause"));
				query.setWhereClause(matcher.group("whereClause"));
				return query;
			}
		}
		
		// delete
		// primer 1: delete where code="BEG"
		// primer 2: delete where country="RS" or country="HR"
		{
			String regex = "^delete\\s+where\\s+(?<whereClause>.+)$";
			Pattern pattern = Pattern.compile(regex);
			Matcher matcher = pattern.matcher(statement);			
			if (matcher.matches()) {
				Expression delete = new Expression(statement, Command.DELETE);
				delete.setWhereClause(matcher.group("whereClause"));
				return delete;
			}
		}
		
		// add
		// primer 1: add BEG,Belgrad Nikola Tesla Airport,RS,Central Serbia,272,44.81827305,20.302369607310077
		{
			String regex = "^add\\s+(?<row>.+)$";
			Pattern pattern = Pattern.compile(regex);
			Matcher matcher = pattern.matcher(statement);			
			if (matcher.matches()) {
				Expression add = new Expression(statement, Command.ADD);
				add.setRow(matcher.group("row"));
				return add;
			}
		}
		
		System.err.println("TODO: unknown statement: " + statement);		
		return null;
	}

	public void execute(FactTable table, boolean withIndexes) throws Exception {
		long t0 = System.currentTimeMillis();
		System.out.println("\nExecute: " + this.statement);

		switch(command) {
		case QUERY:
			query(table, withIndexes);
			break;
		case ADD:
			add(table);
			break;
		case DELETE:
			delete(table, withIndexes);
			break;
		default:
			System.err.println("TODO: command not implemented yet: " + command);
			break;
		}
		long t1 = System.currentTimeMillis();
		System.out.println("Elapsed time=" + (t1-t0) + "ms");					
	}

	private void add(FactTable table) throws Exception {
		table.add(row);		
	}

	private void delete(FactTable table, boolean withIndexes) throws Exception {
		Filter filter = Filter.parse(whereClause);

		// select rows
		ResultSet rs = Query.execute(table, filter, withIndexes);
		while(rs.hasNext()) {
			Row row = rs.next();
			if(row != null) {
				System.out.println("  " + row);
				table.delete(row.getRownum());
			}
		}
	}

	private void query(FactTable table, boolean withIndexes) throws Exception {
		Filter filter = Filter.parse(whereClause);

		// select rows
		if("*".equals(selectClause)) {	
			ResultSet rs = Query.execute(table, filter, withIndexes);
			System.out.println("Rows: ");
			while(rs.hasNext()) {
				Row row = rs.next();
				if(row != null)
					System.out.println("  " + row);
			}
			
			return;
		}

		// aggregate value
		StringBuilder sb = new StringBuilder();

		String[] cols = selectClause.split(","); 
		for(int i = 0; i < cols.length; i++) {
			String s = cols[i].trim();
			
			// primer 1: min(elevation)
			// primer 2: count(*)
			String regex = "^(?<operation>\\w+)\\((?<field>[^)]+)\\)$";
			Pattern pattern = Pattern.compile(regex);
			Matcher matcher = pattern.matcher(s);			
			if (matcher.matches()) {
				Aggregation operation = Aggregation.valueOf(matcher.group("operation").toUpperCase());
				String field = matcher.group("field");
				
				if(i > 0)
					sb.append(", ");
				
				switch(operation) {
				case COUNT:
					sb.append(Query.count(table, filter, withIndexes));
					break;
				case SUM:
					sb.append(Query.sum(table, field, filter, withIndexes));
					break;
				case MIN:
					sb.append(Query.min(table, field, filter, withIndexes));
					break;
				case MAX:
					sb.append(Query.max(table, field, filter, withIndexes));
					break;
				case AVG:
					sb.append(Query.avg(table, field, filter, withIndexes));
					break;
				default:
					sb.append("TODO: " + operation);
					break;					
				}
			}	
			else {
				System.out.println("TODO: not matches: " + s);
			}
		}
		System.out.println("Result: ");
		System.out.println("  " + sb.toString());
		
		// System.out.println("TODO: select clause not implemented yet: " + selectClause);
	}
	
}
