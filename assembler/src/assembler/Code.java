package assembler;

import java.util.HashMap;

public class Code {
	HashMap<Character, Integer> destTable;
	HashMap<String, Integer> jumpTable;
	HashMap<String, String> compTable;

	Code() {
		this.destTable = new HashMap<Character, Integer>();
		this.destTable.put('M', 1);
		this.destTable.put('D', 2);
		this.destTable.put('A', 4);

		this.compTable = new HashMap<String, String>();
		this.compTable.put("0", "0101010");
		this.compTable.put("1", "0111111");
		this.compTable.put("-1", "0111010");
		this.compTable.put("D", "0001100");
		this.compTable.put("A", "0110000");
		this.compTable.put("M", "1110000");
		this.compTable.put("!D", "0001101");
		this.compTable.put("!A", "0110001");
		this.compTable.put("!M", "1110001");
		this.compTable.put("-D", "0001111");
		this.compTable.put("-A", "0110011");
		this.compTable.put("-M", "1110011");
		this.compTable.put("D+1", "0011111");
		this.compTable.put("A+1", "0110111");
		this.compTable.put("M+1", "1110111");
		this.compTable.put("D-1", "0001110");
		this.compTable.put("A-1", "0110010");
		this.compTable.put("M-1", "1110010");
		this.compTable.put("D+A", "0000010");
		this.compTable.put("D+M", "1000010");
		this.compTable.put("D-A", "0010011");
		this.compTable.put("D-M", "1010011");
		this.compTable.put("A-D", "0000111");
		this.compTable.put("M-D", "1000111");
		this.compTable.put("D&A", "0000000");
		this.compTable.put("D&M", "1000000");
		this.compTable.put("D|A", "0010101");
		this.compTable.put("D|M", "1010101");

		this.jumpTable = new HashMap<String, Integer>();
		this.jumpTable.put("JGT", 1);
		this.jumpTable.put("JEQ", 2);
		this.jumpTable.put("JGE", 3);
		this.jumpTable.put("JLT", 4);
		this.jumpTable.put("JNE", 5);
		this.jumpTable.put("JLE", 6);
		this.jumpTable.put("JMP", 7);
	}

	public String encode(String dest, String comp, String jump) {
		return String.format("111%s%s%s", this.comp(comp), this.dest(dest), this.jump(jump));
	}

	private String dest(String dest) {
		int sum = 0;

		if (dest == null) {
			return this.toBinary3(sum);
		}

		for (char d : dest.toCharArray()) {
			sum += this.destTable.get(d);
		}

		return this.toBinary3(sum);
	}

	private String toBinary3(int dest) {
		return String.format("%3s", Integer.toBinaryString(dest)).replace(" ", "0");
	}

	private String comp(String comp) {
		return this.compTable.get(comp);
	}

	private String jump(String jump) {
		if (jump == null) {
			return this.toBinary3(0);
		} else {
			return this.toBinary3(this.jumpTable.get(jump));
		}
	}
}
