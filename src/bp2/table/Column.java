package bp2.table;

import bp2.model.ColumnType;
import bp2.model.DataType;

public class Column {
	String name;
	DataType dataType;
	ColumnType columnType;
		
	public Column(String name, DataType dataType, ColumnType columnType) {
		super();
		this.name = name;
		this.dataType = dataType;
		this.columnType = columnType;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public DataType getDataType() {
		return dataType;
	}

	public void setDataType(DataType dataType) {
		this.dataType = dataType;
	}

	public ColumnType getColumnType() {
		return columnType;
	}

	public void setColumnType(ColumnType columnType) {
		this.columnType = columnType;
	}

	@Override
	public String toString() {
		return "Column [name=" + name + ", dataType=" + dataType + ", columnType=" + columnType + "]";
	}
}
