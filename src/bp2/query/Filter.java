package bp2.query;

import java.util.ArrayList;
import java.util.List;

import bp2.model.Operator;

public class Filter {
	List<Condition<?>> conditions = new ArrayList<>();
	
	public Filter() {
		super();
	}	

	public static Filter parse(String whereClause) {		
		FilterBuilder fb = new FilterBuilder();
		
		String s = whereClause;
		Operator operator = null;
		
		while(!s.isEmpty()) {
			// System.out.println(s);
			int p = s.indexOf("=");
			if(p < 0)
				break;
			String name = s.substring(0, p);
			// System.out.println("  column: " + name);
			
			String value = null;
			
			s = s.substring(p + 1);
			if(s.startsWith("\"")) {
				p = s.indexOf("\"", 1);
				if(p < 0)
					break;
				value = s.substring(1, p);
				s = s.substring(p + 1);				
			}			
			else {
				p = s.indexOf(" ");
				if(p <= 0) {
					value = s;
					s = "";
				}
				else {
					value = s.substring(0, p);
					s = s.substring(p);				
				}
			}
			// System.out.println("  value: " + value);
			
			if(operator == null)
				fb = fb.where(name, value);
			else {
				if(operator == Operator.OR) {
					fb = fb.or(name, value);
					operator = null;
				}
				else
				if(operator == Operator.AND) {
					fb = fb.and(name, value);
					operator = null;
				}					
			}
			
			if(s.startsWith(" or ")) {
				operator = Operator.OR;
				s = s.substring(" or ".length());
				continue;
			}
			if(s.startsWith(" and ")) {
				operator = Operator.AND;
				s = s.substring(" and ".length());
				continue;
			}			
		}
		
		if(!s.isEmpty()) {
			System.out.println("Where clause not fully parsed: " + s);
			return null;
		}
	
		return fb.build();
	}

	public List<Condition<?>> getConditions() {
		return conditions;
	}

	@SuppressWarnings("unchecked")
	public void where(String name, Comparable<?> value) {
		conditions.add(new Condition(name, value));
	}

	@SuppressWarnings("unchecked")
	public void or(String name, Comparable<?> value) {
		conditions.add(new Condition(Operator.OR, name, value));
	}
	
	@SuppressWarnings("unchecked")
	public void and(String name, Comparable<?> value) {
		conditions.add(new Condition(Operator.AND, name, value));
	}
}
