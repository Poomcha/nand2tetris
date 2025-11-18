package assembler;

import java.util.HashMap;

public class SymbolTable {
	HashMap<String, Integer> symbols;

	int next;

	SymbolTable() {
		this.symbols = new HashMap<String, Integer>();
		this.next = 16;

		// Initialization
		this.symbols.put("SP", 0);
		this.symbols.put("LCL", 1);
		this.symbols.put("ARG", 2);
		this.symbols.put("THIS", 3);
		this.symbols.put("THAT", 4);

		for (int i = 0; i <= 15; i++) {
			this.symbols.put(String.format("R%d", i), i);
		}

		this.symbols.put("SCREEN", 16384);
		this.symbols.put("KBD", 24576);
	}

	public void addEntry(String symbol, int address) {
		this.symbols.put(symbol, address);
	}
	
	public void addEntry(String symbol) {
		this.symbols.put(symbol, this.next);
		this.next++;
	}

	public boolean contains(String symbol) {
		return this.symbols.containsKey(symbol);
	}

	public int getAddress(String symbol) {
		return this.symbols.get(symbol);
	}
}
