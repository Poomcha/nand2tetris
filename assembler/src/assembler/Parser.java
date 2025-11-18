package assembler;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.stream.Stream;

public class Parser {
	String inputPath;
	String outputPath;

	int lines;
	int currentLine;

	SymbolTable symbols;
	Code code;

	HashMap<Integer, WrapperCommand> commands;

	Parser(String inputPath) {
		this.lines = 0;
		this.currentLine = 0;

		this.inputPath = inputPath;
		this.outputPath = inputPath.replace("asm", "hack");

		this.commands = new HashMap<Integer, WrapperCommand>();

		this.symbols = new SymbolTable();
		this.code = new Code();
	}

	public void parse() {
		// 1st Pass
		try (Stream<String> lines = Files.lines(Paths.get(this.inputPath))) {
			lines.forEach((String line) -> {
				WrapperCommand wCommand = new WrapperCommand(line);
				if (wCommand.isInstruction()) {
					if (wCommand.isLabel()) {
						this.symbols.addEntry(wCommand.getCommand(), this.currentLine);
					}
					if (wCommand.isCommand()) {
						this.commands.put(this.currentLine, wCommand);
						this.lines += 1;
						this.currentLine += 1;
					}
				}
			});
		} catch (IOException e) {
			e.printStackTrace();
		}

		// 2nd Pass
		try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(this.outputPath))) {
			for (int i = 0; i < this.lines; i++) {
				writer.write(this.commands.get(i).translate(this.symbols, this.code));

				if (i < this.lines - 1)
					writer.newLine();

				System.out.println("Wrote: " + this.commands.get(i).translate(this.symbols, this.code));
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		System.out.println("Operation successful");
	}
}

abstract class AbsCommand {
	String command;

	AbsCommand(String command) {
		this.command = command;
	}

	public boolean isInstruction() {
		return true;
	}

	public boolean isCommand() {
		return false;
	}

	public boolean isLabel() {
		return false;
	}

	public String getCommand() {
		return this.command;
	}

	abstract String translate(SymbolTable symbols, Code code);
}

class WrapperCommand {
	AbsCommand command;

	WrapperCommand(String command) {
		command = command.trim();
		if (command.startsWith("//") || command.isBlank() || command.isEmpty()) {
			this.command = new NotCommand(command);
		} else {
			String uncommented = command.split("//")[0].trim();
			if (uncommented.startsWith("@")) {
				this.command = new ACommand(uncommented.replace("@", ""));
			} else if (uncommented.startsWith("(") && uncommented.endsWith(")")) {
				this.command = new LCommand(uncommented.replaceAll("[()]", ""));
			} else {
				this.command = new CCommand(uncommented);
			}
		}
	}

	public boolean isInstruction() {
		return this.command.isInstruction();
	}

	public boolean isCommand() {
		return this.command.isCommand();
	}

	public boolean isLabel() {
		return this.command.isLabel();
	}

	public String getCommand() {
		return this.command.getCommand();
	}

	public String translate(SymbolTable symbols, Code code) {
		return this.command.translate(symbols, code);
	}
}

class ACommand extends AbsCommand {

	ACommand(String command) {
		super(command);
	}

	public boolean isCommand() {
		return true;
	}

	@Override
	public String translate(SymbolTable symbols, Code code) {
		// command is not symbol
		if (this.command.matches("\\d+")) {
			return this.toBinary16(this.command);
		}
		// command is a symbol
		else {
			// symbol is registered
			if (symbols.contains(this.command)) {
				return this.toBinary16(symbols.getAddress(this.command));
			}
			// symbol is not registered
			else {
				symbols.addEntry(this.command);

				return this.toBinary16(symbols.getAddress(this.command));

			}
		}
	}

	private String toBinary16(String command) {
		return String.format("%16s", Integer.toBinaryString(Integer.parseInt(command))).replace(" ", "0");
	}

	private String toBinary16(Integer address) {
		return this.toBinary16(address.toString());
	}
}

class CCommand extends AbsCommand {

	CCommand(String command) {
		super(command);
	}

	@Override
	public boolean isCommand() {
		return true;
	}

	@Override
	public String translate(SymbolTable symbols, Code code) {
		return code.encode(this.dest(), this.comp(), this.jump());
	}

	private String dest() {
		if (this.command.contains("=")) {
			return this.command.split("=")[0];
		} else {
			return null;
		}
	}

	private String comp() {
		String dest = this.dest();
		String jump = this.jump();

		String comp = this.command;

		if (dest != null) {
			comp = comp.split("=")[1];
		}

		if (jump != null) {
			comp = comp.split(";")[0];
		}

		return comp;
	}

	private String jump() {
		if (this.command.contains(";")) {
			return this.command.split(";")[1];
		} else {
			return null;
		}
	}

}

class LCommand extends AbsCommand {

	LCommand(String command) {
		super(command);
	}

	@Override
	public boolean isLabel() {
		return true;
	}

	@Override
	public String translate(SymbolTable symbols, Code code) {
		throw new RuntimeException("Can't translate labels.");
	}

}

class NotCommand extends AbsCommand {

	NotCommand(String command) {
		super(command);
	}

	@Override
	public boolean isInstruction() {
		return false;
	}

	@Override
	public String translate(SymbolTable symbols, Code code) {
		throw new RuntimeException("Can't translate comments.");
	}
}
