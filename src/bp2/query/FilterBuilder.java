package bp2.query;

public class FilterBuilder {
	Filter filter;
		
	public FilterBuilder() {
		super();
		this.filter = new Filter();
	}

	public Filter build() {
		return filter;
	}

	public FilterBuilder where(String name, Comparable<?> value) {
		filter.where(name, value);
		return this;
	}
	
	public FilterBuilder or(String name, Comparable<?> value) {
		filter.or(name, value);
		return this;
	}

	public FilterBuilder and(String name, Comparable<?> value) {
		filter.and(name, value);
		return this;
	}
}
