package core;

public class Parser{
	public Token curr;
	public Token prev;
	public Tokenizer tok = new Tokenizer();
	public String error = "?";
	public int errorCount;
}
