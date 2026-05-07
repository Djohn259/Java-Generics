import java.util.Scanner;

public class Analyzer {
	private ScopedMap<String, Integer> map = new ScopedMap<String, Integer>();
	private String res;
	
	/**
	 * Construct an Analyzer.
	 */
	public Analyzer(){
		map = new ScopedMap<String, Integer>();
		res = "";
	}

	/**
	 * Analyze a block and return it with indentation and scope info.
	 * @param input the block to analyze
	 */
	public String analyze(String input) {
		Scanner sc = new Scanner(input);
		int idx = 1;
		
		sc.useDelimiter("\\s");
		
		while (sc.hasNext()) {
			// check that it must begin with begin
			// add to the string and enter scope to change indent
			if (sc.hasNext("begin")) {
				indentation();
				res = res + sc.next();
				map.enterScope();
			}
			
			// do not allow anything other than begin and end to be at the global level
			else if (map.getNestingLevel() == 0)
				throw new IllegalArgumentException();
			
			// add end to the string and lower the indent level
			else if (sc.hasNext("end")) {
				// if end is at the nesting level of one check to make sure nothing comes after
				// to keep it correct to the grammar's specification
				if (map.getNestingLevel() == 1) {
					map.exitScope();
					indentation();
					res = res + sc.next();
					
					if (sc.hasNext())
						throw new IllegalArgumentException();
				}
				else {
					map.exitScope();
					indentation();
					res = res + sc.next();
				}
			}
			
			// check for any other keywords from the grammar
			else {
				indentation();
					
				if (sc.hasNext("pass"))
					res = res + sc.next();
				
				else if (sc.hasNext("declare")) {
					res = res + sc.next() + " ";
					String i = sc.next();		// needed for the name of the declaration
					
					// add the new name to the map's nesting level
					// increase the value stored with the key
					if (map.isLocal(i) == false) {
						map.put(i, idx);
						idx++;
						res = res + i + " {declaration " + map.get(i) + "}";
					}
					// if the key is local then do not increase the value and add to the string
					// that the declaration was illegal
					else 
						res = res + i + " {illegal redeclaration}";
				}
				else if (sc.hasNext("use")) {
					res = res + sc.next() + " ";
					String i = sc.next();		// needed for the name
						
					// if the key has not value then it was an illegal use
					if (map.get(i) == null)
						res = res + i + " {illegal undeclared use}";
					// else reference the value from the key
					else
						res = res + i + " {references declaration " + map.get(i) + "}";
				}
				// throw an error whenever there is no keyword used from the grammar
				else
					throw new IllegalArgumentException();
			}
			// start a new line before looping back
			res = res + "\n";
		}
		
		// return the string only if the map is back at the global level
		// throw an error otherwise because it does not fit the grammar
		sc.close();
		if (map.getNestingLevel() == 0)
			return res;
		else
			throw new IllegalArgumentException();
	}
	
	/*
	 * Add indents to the beginning of a new line based on where the nesting level is
	 */
	public void indentation() {
		for (int i = 0; i < map.getNestingLevel(); i++)
			res = res + "  ";
	}	
}
