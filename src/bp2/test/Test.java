package bp2.test;

import java.io.InputStream;

import bp2.table.FactTable;
import bp2.table.Schema;

public class Test {
	public static void main(String[] args) throws Exception {
		Schema schema;
		
		try(InputStream in = Schema.class.getResourceAsStream("/data/schema.txt")) {
			schema = new Schema(in);
			System.out.println(schema);
		}

		FactTable table = new FactTable(schema);

		try(InputStream in = Schema.class.getResourceAsStream("/data/data.txt")) {
			table.load(in);
			System.out.println("Data loaded [rows=" + table.size() + "]\n");
			// table.dump();			
		}

		boolean withIndexes = true;
		
		try(InputStream in = Schema.class.getResourceAsStream("/data/statements.txt")) {
			if(withIndexes)
				System.out.println("****************************** EXECUTE SCRIPT [ INDEX ] ****************************** ");
			else
				System.out.println("****************************** EXECUTE SCRIPT [ NO INDEX ] ****************************** ");
			table.executeScript(in, withIndexes);
		}
		
		// table.drop();
		
		System.out.println("Done.");
	}
}
