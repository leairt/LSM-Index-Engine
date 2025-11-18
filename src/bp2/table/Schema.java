package bp2.table;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import bp2.model.ColumnType;
import bp2.model.DataType;

public class Schema {
	List<Column> columns;
	
	public Schema(InputStream in) throws IOException {
		super(); 
		this.columns = new ArrayList<>();
		
		Properties props = new Properties();
		props.load(in);
		
		try {
			String id = props.getProperty("ID");			
			add(id.split(" ")[0], DataType.valueOf(id.split(" ")[1]), ColumnType.ID);
			
			long dims = Long.parseLong(props.getProperty("Dims"));
			for(int i = 0; i < dims; i++) {
				String d = props.getProperty("D" + i);
				add(d.split(" ")[0], DataType.valueOf(d.split(" ")[1]), ColumnType.DIM);
			}

			long facts = Long.parseLong(props.getProperty("Facts"));
			for(int i = 0; i < facts; i++) {
				String f = props.getProperty("Fact" + i);
				add(f.split(" ")[0], DataType.valueOf(f.split(" ")[1]), ColumnType.FACT);
			}
		}
		catch(Exception e) {
			e.printStackTrace();
			throw new IOException("Invalid schema definition: " + e.getMessage());
		}
	}

	public List<Column> getColumns() {
		return columns;
	}

	public void setColumns(List<Column> columns) {
		this.columns = columns;
	}
	
	private void add(String name, DataType dataType, ColumnType columnType) {
		this.columns.add(new Column(name, dataType, columnType));
	}
	
	@Override
	public String toString() {
		StringBuilder sb = new  StringBuilder();
		sb.append("Schema: \n");
		for(Column column: columns) {
			sb.append("  " + column + "\n");
		}
		return sb.toString();
	}	
}
