package bubble.keks.taschenrechner;
import java.math.RoundingMode;
import calculator2.UnifiedReal;
import creals.CR;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.math.BigInteger;
public class Core{
	static int base = 10;
	static UnifiedReal baseReal= new UnifiedReal(base);
	static ButtonKind nextButton(Tokenizer t){
		t.offset += 1;
		if (t.offset < t.data.size()){
			t.bk = t.data.get(t.offset);
		} else {
			t.bk = ButtonKind.None;
		}
		return t.bk;
	}
	static Token getToken(Tokenizer t){
		var tok = new Token();
		tok.offset = t.offset;
		ButtonKind bk = t.bk;
		nextButton(t);
		boolean exhaust = switch (bk){
		case None->{
			tok.kind = TokenKind.Eof;
			yield true;
		}
		case Backspace,
		     Equals,
		     Clear,
		     Shift -> {
			tok.kind = TokenKind.Invalid;
			yield true;
		}
		case Num0,
		     Num1,
		     Num2,
		     Num3,
		     Num4,
		     Num5,
		     Num6,
		     Num7,
		     Num8,
		     Num9 -> {
			tok.kind = TokenKind.Num;
num_loop:		while (true){
				switch (t.bk){
				case Num0,
				     Num1,
				     Num2,
				     Num3,
				     Num4,
				     Num5,
				     Num6,
				     Num7,
				     Num8,
				     Num9 -> {
					nextButton(t);
					}
				default ->{
					break num_loop;
				}
				}
			}
			yield true;
		}
		case Add -> {
			tok.kind = TokenKind.Add;
			yield true;
		}
		case Sub -> {
			tok.kind = TokenKind.Sub;
			yield true;
		}
		case Mul -> {
			tok.kind = TokenKind.Mul;
			yield true;
		}
		case Div -> {
			tok.kind = TokenKind.Div;
			yield true;
		}
		case Dot -> {
			tok.kind = TokenKind.Dot;
			yield true;
		}
		case LPar -> {
			tok.kind = TokenKind.LParen;
			yield true;
		}
		case Rpar -> {
			tok.kind = TokenKind.RParen;
			yield true;
		}
		case Pi -> {
			tok.kind = TokenKind.Pi;
			yield true;
		}
		};
		if (tok.kind != TokenKind.Eof){
			tok.text = t.data.subList(tok.offset, t.offset);
		}
		return tok;
		
	}

	static UnifiedReal addSub(Parser p) {
		UnifiedReal left = mulDiv(p);
		if (left == null) return null;
		while (true) {
			if (p.curr.kind == TokenKind.Add) {
				advanceToken(p);
				UnifiedReal right = mulDiv(p);
				if (right == null) return null;
				left = left.add(right);
			} else if (p.curr.kind == TokenKind.Sub) {
				advanceToken(p);
				UnifiedReal right = mulDiv(p);
				if (right == null) return null;
				left = left.subtract(right);
			} else {
				break;
			}
		}
		return left;
	}

	static UnifiedReal mulDiv(Parser p) {
		UnifiedReal left = unaryOrParen(p);
		if (left == null) return null;
loop:		while (true) {
			switch (p.curr.kind){
			case Mul ->{
				advanceToken(p);
				UnifiedReal right = unaryOrParen(p);
				if (right == null) return null;
				left = left.multiply(right);
			}
			case Div ->{
				advanceToken(p);
				UnifiedReal right = unaryOrParen(p);
				if (right == null) return null;
				if (right.definitelyZero()) return null;
				left = left.divide(right);
			}
			case Num, LParen -> {
				// Implicit multiplication: 2(3), 2 3, etc.
				UnifiedReal right = unaryOrParen(p);
				if (right == null) return null;
				left = left.multiply(right);
			}
			default ->{
				break loop;
			}
			}
		}
		return left;
	}
	
	static UnifiedReal unaryOrParen(Parser p) {
		if (p.curr.kind == TokenKind.Sub) {
			advanceToken(p);
			UnifiedReal inner = unaryOrParen(p);
			if (inner == null) return null;
			return inner.negate();
		}

		return parenOrDot(p);
	}
	static Token expectToken(Parser p, TokenKind kind){
		if (p.curr.kind != kind){
			p.errorCount += 1;
			p.error = "expected " + kind + " at " + p.curr.offset + " got " + p.curr.kind;
		}
		return advanceToken(p);
	}
	static Token advanceToken(Parser p){
		p.prev = p.curr;
		p.curr = getToken(p.tok);
		return p.curr;
	}
	static String numToString(Token num){
		StringBuilder sb = new StringBuilder();
		assert(num.kind == TokenKind.Num);
		for (ButtonKind b : num.text){
			Character digit = toDigit(b);
			sb.append(digit);
		}
		String str = sb.toString();
		assert(str != null);
		return str;
	}
	static UnifiedReal dotOrNum(Parser p){
		UnifiedReal ret = null;
		switch (p.curr.kind){
		case Num -> {
			var numTok = advanceToken(p);
			var numText = numToString(numTok);
			var num = new UnifiedReal(CR.valueOf(numText, base));
			ret = num;
			if (p.curr.kind == TokenKind.Dot){
				advanceToken(p);
				var divTok = expectToken(p, TokenKind.Num);
				var div = new UnifiedReal(CR.valueOf(numToString(divTok), base));
				var adjustedDiv = div.divide(baseReal.pow(UnifiedReal.valueOf(divTok.text.size())));
				ret = num.multiply(adjustedDiv);
			}
		}
		case Dot -> {
			advanceToken(p);
			var divTok = expectToken(p, TokenKind.Num);
			var div = new UnifiedReal(CR.valueOf(numToString(divTok), base));
			var adjustedDiv = div.divide(new UnifiedReal(base * divTok.text.size()));
			ret = adjustedDiv;
		}
		case Pi -> {
			advanceToken(p);
			ret = UnifiedReal.PI;
		}
		}
		return ret;
	}
	static UnifiedReal parenOrDot(Parser p) {
		if (p.curr.kind == TokenKind.LParen) {
			advanceToken(p);
			UnifiedReal expr = addSub(p);
			if (expr == null) return null;
			if (p.curr.kind == TokenKind.RParen) {
				advanceToken(p);
			} else if (p.curr.kind == TokenKind.Eof) {
				// Automatically close parentheses at end of input.
			} else {
				return null;
			}

			return expr;
		}

		return dotOrNum(p);
	}

	final Set<ButtonKind> DIGIT_TOKENS = new HashSet<>(Arrays.asList(
		ButtonKind.Num0,
		ButtonKind.Num1,
		ButtonKind.Num2,
		ButtonKind.Num3,
		ButtonKind.Num4,
		ButtonKind.Num5,
		ButtonKind.Num6,
		ButtonKind.Num7,
		ButtonKind.Num8,
		ButtonKind.Num9
	));

	static Character toDigit(ButtonKind button) {
		Character ret = switch (button) {
		case Num0 ->
			'0';
		case Num1 ->
			'1';
		case Num2 ->
			'2';
		case Num3 ->
			'3';
		case Num4 ->
			'4';
		case Num5 ->
			'5';
		case Num6 ->
			'6';
		case Num7 ->
			'7';
		case Num8 ->
			'8';
		case Num9 ->
			'9';
		default ->
			'?';
		};
		return ret;
	}
	static UnifiedReal evaluate(Parser p) {
		UnifiedReal result = addSub(p);
		return result;
	}
}
enum TokenKind{
	Invalid,
	Eof,
	Num,
	Dot,
	Pi,
	Mul,
	Div,
	Add,
	Sub,
	LParen,
	RParen,
}
class Token{
	TokenKind kind = TokenKind.Invalid;
	List<ButtonKind> text;
	int offset;
}
class Parser{
	Token curr;
	Token prev;
	Tokenizer tok = new Tokenizer();
	String error = "?";
	int errorCount;
}
class Tokenizer{
	ButtonKind bk;
	int offset = -1;
	ArrayList<ButtonKind> data;
}
enum ButtonKind {
	None,
	Num0,
	Num1,
	Num2,
	Num3,
	Num4,
	Num5,
	Num6,
	Num7,
	Num8,
	Num9,
	Add,
	Sub,
	Mul,
	Backspace,
	Div,
	Dot,
	Equals,
	Clear,
	LPar,
	Rpar,
	Shift,
	Pi,
}

enum UIKind {
	BACKGROUND,
	RES_DISPLAY,
	IN_DISPLAY,
	BUT_NUM,
	BUT_OP,
	BUT_AC,
}
