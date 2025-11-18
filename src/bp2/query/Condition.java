package bp2.query;

import bp2.model.Operator;

public class Condition<T extends Comparable<T>> {
	String column;
	T value;
	Operator operand;
	
	public Condition(String column, T value) {
		super();
		this.column = column;
		this.value = value;
		this.operand = null;
	}

	public Condition(Operator operand, String column, T value) {
		super();
		this.operand = operand;
		this.column = column;
		this.value = value;
	}

	public String getColumn() {
		return column;
	}

	public void setColumn(String column) {
		this.column = column;
	}

	public T getValue() {
		return value;
	}

	public void setValue(T value) {
		this.value = value;
	}

	public Operator getOperand() {
		return operand;
	}

	public void setOperand(Operator operand) {
		this.operand = operand;
	}

	@Override
	public String toString() {
		return "Condition [operand=" + operand + ", column=" + column + ", value=" + value + "]";
	}	
}
