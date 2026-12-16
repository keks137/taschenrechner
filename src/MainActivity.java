package bubble.keks.taschenrechner;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import java.math.RoundingMode;
import calculator2.UnifiedReal;
import creals.CR;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.math.BigInteger;

class ThemeColors {
	int col;
	int text;

	ThemeColors(int col, int text) {
		this.col = col;
		this.text = text;
	}
}

class Theme {
	ThemeColors background;
	ThemeColors inDisplay;
	ThemeColors resDisplay;
	ThemeColors butNumber;
	ThemeColors butOperator;
	ThemeColors butAction;

	Theme(
		ThemeColors background,
		ThemeColors inDisplay,
		ThemeColors resDisplay,
		ThemeColors butNumber,
		ThemeColors butAction,
		ThemeColors butOperator
		) {
		this.background = background;
		this.inDisplay = inDisplay;
		this.resDisplay = resDisplay;
		this.butNumber = butNumber;
		this.butOperator = butOperator;
		this.butAction = butAction;

	}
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

class CalcState {
	Mode mode = Mode.CALC;
	String strResult = "";
	ArrayList<ButtonKind> tokens = new ArrayList<>();
	int tpos = 0;
	boolean allowFallback = false;
	boolean shifted = false;
}

class CalcViews {
	LinearLayout root;
	TextView inp;
	TextView res;
	GridLayout pad;

	CalcViews(
		LinearLayout root,
		TextView inp,
		TextView res,
		GridLayout pad

	) {
		this.root = root;
		this.inp = inp;
		this.res = res;
		this.pad = pad;

	}
}

class ConvertViews {
	LinearLayout root;
	TextView inp;
	TextView res;
	GridLayout pad;
	Spinner fromUnit;
	Spinner toUnit;
	Button convertButton;

	ConvertViews(
		LinearLayout root,
		TextView inp,
		TextView res,
		GridLayout pad,
		Spinner fromUnit,
		Spinner toUnit,
		Button convertButton
	) {
		this.root = root;
		this.inp = inp;
		this.res = res;
		this.pad = pad;
		this.fromUnit = fromUnit;
		this.toUnit = toUnit;
		this.convertButton = convertButton;
	}
}

enum Mode {CALC, CONVERT}


public class MainActivity extends Activity {
	static Theme CWELT_THEME = new Theme(new ThemeColors(Color.parseColor("#000000"), Color.parseColor("#FEED01")), new ThemeColors(Color.parseColor("#000000"), Color.parseColor("#FEED01")), new ThemeColors(Color.parseColor("#000000"), Color.parseColor("#FEED01")), new ThemeColors(Color.parseColor("#FEED01"), Color.parseColor("#000000")), new ThemeColors(Color.parseColor("#5F5F5F"), Color.parseColor("#FEED01")), new ThemeColors(Color.parseColor("#DBDBDB"), Color.parseColor("#000000")));
	static ButtonKind[] BUTTON_LAYOUT = {
		ButtonKind.Shift,
		ButtonKind.None,
		ButtonKind.None,
		ButtonKind.None,
		ButtonKind.None,
		ButtonKind.Num7,
		ButtonKind.Num8,
		ButtonKind.Num9,
		ButtonKind.Add,
		ButtonKind.Sub,
		ButtonKind.Num4,
		ButtonKind.Num5,
		ButtonKind.Num6,
		ButtonKind.Mul,
		ButtonKind.Div,
		ButtonKind.Num1,
		ButtonKind.Num2,
		ButtonKind.Num3,
		ButtonKind.LPar,
		ButtonKind.Rpar,
		ButtonKind.Clear,
		ButtonKind.Num0,
		ButtonKind.Dot,
		ButtonKind.Backspace,
		ButtonKind.Equals,
	};
	static ButtonKind[] SHIFTED_LAYOUT = {
		ButtonKind.Shift,
		ButtonKind.None,
		ButtonKind.None,
		ButtonKind.None,
		ButtonKind.None,
		ButtonKind.Num9,
		ButtonKind.Num9,
		ButtonKind.Num9,
		ButtonKind.Add,
		ButtonKind.Sub,
		ButtonKind.Num4,
		ButtonKind.Num5,
		ButtonKind.Num6,
		ButtonKind.Mul,
		ButtonKind.Div,
		ButtonKind.Num1,
		ButtonKind.Num2,
		ButtonKind.Num3,
		ButtonKind.LPar,
		ButtonKind.Rpar,
		ButtonKind.Clear,
		ButtonKind.Num0,
		ButtonKind.Pi,
		ButtonKind.Backspace,
		ButtonKind.Equals,
	};
	int base = 10;
	UnifiedReal baseReal= new UnifiedReal(base);
	int scale = 10;
	CalcState state = new CalcState();
	Theme theme = CWELT_THEME;
	CalcViews calc;
	ConvertViews convert;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		Window window = getWindow();
		window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
		window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
		window.setNavigationBarColor(Color.BLACK);
		window.setNavigationBarDividerColor(Color.BLACK);


		state = new CalcState();
		calc = buildCalcScreen();
		convert = buildConvertScreen();


		FrameLayout root = new FrameLayout(this);
		root.addView(calc.root);
		convert.root.setVisibility(View.GONE);
		root.addView(convert.root);
		setContentView(root);
	}

	CalcViews buildCalcScreen() {
		TextView input = new TextView(this);
		input.setText("");
		input.setTextSize(24f);
		input.setTextColor(theme.inDisplay.text);
		input.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
		input.setPadding(dp(16), dp(16), dp(16), dp(8));

		TextView result = new TextView(this);
		result.setText("0");
		result.setTextSize(48f);
		result.setTextColor(theme.resDisplay.text);
		result.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
		result.setPadding(dp(16), dp(8), dp(16), dp(32));
		result.setTextIsSelectable(true);

		GridLayout pad = buildButtonGrid(
			bkind -> handleCalcInput(bkind)
		);

		LinearLayout root = new LinearLayout(this);
		root.setOrientation(LinearLayout.VERTICAL);
		root.setBackgroundColor(theme.background.col);
		root.setPadding(dp(16), dp(16), dp(16), dp(16));

		root.addView(modeToggle(() -> switchMode(Mode.CONVERT)));
		root.addView(input);
		root.addView(result);

		View spacer = new View(this);
		spacer.setLayoutParams(
			new LinearLayout.LayoutParams(
				LinearLayout.LayoutParams.MATCH_PARENT,
				0,
				1f
			)
		);

		root.addView(spacer);
		root.addView(pad);

		return new CalcViews(root, input, result, pad);
	}

	ConvertViews buildConvertScreen() {
		TextView input = new TextView(this);
		input.setText("0");
		input.setTextSize(32f);
		input.setTextColor(theme.inDisplay.text);
		input.setGravity(Gravity.END);
		input.setPadding(dp(16), dp(24), dp(16), dp(8));

		TextView result = new TextView(this);
		result.setText("0");
		result.setTextSize(48f);
		result.setTextColor(theme.resDisplay.text);
		result.setGravity(Gravity.END);
		result.setPadding(dp(16), dp(32), dp(16), dp(16));

		Spinner fromUnit = new Spinner(this);
		Spinner toUnit = new Spinner(this);

		LinearLayout unitRow = new LinearLayout(this);
		unitRow.setOrientation(LinearLayout.HORIZONTAL);
		unitRow.setWeightSum(2f);

		fromUnit.setLayoutParams(
			new LinearLayout.LayoutParams(0, dp(48), 1f)
		);
		toUnit.setLayoutParams(
			new LinearLayout.LayoutParams(0, dp(48), 1f)
		);

		unitRow.addView(fromUnit);
		unitRow.addView(toUnit);

		Button convertButton = new Button(this);
		convertButton.setText("Convert");
		convertButton.setTextSize(24f);
		convertButton.setBackgroundTintList(
			android.content.res.ColorStateList.valueOf(theme.butOperator.col)
		);
		convertButton.setTextColor(theme.butOperator.text);
		convertButton.setOnClickListener(v -> doConversion());

		GridLayout pad = buildButtonGrid(
			bkind -> handleConvertInput(bkind)
		);

		LinearLayout root = new LinearLayout(this);
		root.setOrientation(LinearLayout.VERTICAL);
		root.setBackgroundColor(theme.background.col);
		root.setPadding(dp(16), dp(16), dp(16), dp(16));

		root.addView(modeToggle(() -> switchMode(Mode.CALC)));
		root.addView(input);
		root.addView(unitRow);
		root.addView(convertButton);
		root.addView(result);

		View spacer = new View(this);
		spacer.setLayoutParams(
			new LinearLayout.LayoutParams(
				LinearLayout.LayoutParams.MATCH_PARENT,
				0,
				1f
			)
		);

		root.addView(spacer);
		root.addView(pad);

		return new ConvertViews(
			root, input, result, pad, fromUnit, toUnit, convertButton
		);
	}

	// TODO: replace with shift being on until anything is pressed in the shifted keyboard
	void toggleShift(){
		
	}
	Button modeToggle(Runnable onClick) {
		Button button = new Button(this);
		button.setText("⇄");
		button.setTextSize(20f);
		button.setBackgroundTintList(
			android.content.res.ColorStateList.valueOf(theme.butAction.col)
		);
		button.setTextColor(theme.butAction.text);
		button.setOnClickListener(v -> onClick.run());

		return button;
	}

	interface BKClickListener {
		void onClick(ButtonKind bkind);
	}

	GridLayout buildButtonGrid(BKClickListener onClick) {
		GridLayout grid = new GridLayout(this);
		grid.setRowCount(5);
		grid.setColumnCount(5);

		ButtonKind[] layout = state.shifted ? SHIFTED_LAYOUT : BUTTON_LAYOUT;
		for (ButtonKind bkind : layout) {
			grid.addView(makeButton(bkind, onClick));
		}

		return grid;
	}

	Button makeButton(ButtonKind bkind, BKClickListener onClick) {
		int bgColor;
		int textColor;

		boolean exhaust = switch (bkind) {
		case Equals, Clear, Backspace, Shift ->{
			bgColor = theme.butAction.col;
			textColor = theme.butAction.text;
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
		     Num9,
		     Pi->{
			bgColor = theme.butNumber.col;
			textColor = theme.butNumber.text;
			yield true;
		}
		case None ->{
			bgColor = theme.background.col;
			textColor = theme.background.col;
			yield true;
		}
		case Add,
		     Sub,
		     Mul,
		     Div,
		     Dot,
		     LPar,
		     Rpar ->{
			bgColor = theme.butOperator.col;
			textColor = theme.butOperator.text;
			yield true;
		}
		};

		Button button = new Button(this);
		button.setText(buttonStr(bkind));
		button.setTextSize(24f);
		button.setBackgroundTintList(
			android.content.res.ColorStateList.valueOf(bgColor)
		);
		button.setTextColor(textColor);

		GridLayout.LayoutParams params = new GridLayout.LayoutParams();
		params.width = 0;
		params.height = dp(64);
		params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
		params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
		params.setMargins(dp(4), dp(4), dp(4), dp(4));

		button.setLayoutParams(params);
		button.setOnClickListener(v -> onClick.onClick(bkind));

		return button;
	}

	void switchMode(Mode newMode) {
		state.mode = newMode;

		calc.root.setVisibility(
			newMode == Mode.CALC ? View.VISIBLE : View.GONE
		);

		convert.root.setVisibility(
			newMode == Mode.CONVERT ? View.VISIBLE : View.GONE
		);

		if (newMode == Mode.CONVERT) {
			convert.inp.setText(
				tokensToString(state.tokens).isEmpty()
					? "0"
					: tokensToString(state.tokens)
			);
		}
	}

	void handleCalcInput(ButtonKind bkind) {
		state.allowFallback = true;
		boolean wasShifted = state.shifted;
		boolean exhaust = switch (bkind) {
		case Clear ->{
			state.tokens.clear();
			yield true;
		}
		case Equals ->{
			state.allowFallback = false;
			yield true;
		}
		case Backspace ->{
			if (!state.tokens.isEmpty()) {
				state.tokens.remove(state.tokens.size() - 1);
			}
			yield true;
		}
		case Shift ->{
			state.shifted = true;
			calc.root.removeView(calc.pad);
			calc.pad = buildButtonGrid(key -> handleCalcInput(key));
			calc.root.addView(calc.pad);
			yield true;
		}
		case None,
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
		     Div,
		     Dot,
		     LPar,
		     Pi,
		     Rpar ->{
				state.tokens.add(bkind);
				yield true;
		}
		};
		calculate();
		calc.inp.setText(tokensToString(state.tokens));
		calc.res.setText(
			state.strResult.isEmpty() ? "0" : state.strResult
		);
		if (wasShifted) {
			state.shifted = false;
			calc.root.removeView(calc.pad);
			calc.pad = buildButtonGrid(key -> handleCalcInput(key));
			calc.root.addView(calc.pad);
		}
	}

	void handleConvertInput(ButtonKind bkind) {
		String current = convert.inp.getText().toString();

		boolean wasShifted = state.shifted;
		boolean exhaust = switch (bkind) {
		case Clear ->{
			convert.inp.setText("0");
			yield true;
		}
		case Backspace ->{
			String shortened = current.isEmpty()
				? "0"
				: current.substring(0, current.length() - 1);

			convert.inp.setText(
				shortened.isEmpty() ? "0" : shortened
			);
			yield true;
		}
		case Dot ->{
			if (!current.contains(".")) {
				convert.inp.setText(current + ".");
			}
			yield true;
		}
		case Shift ->{
			state.shifted = true;
			convert.root.removeView(convert.pad);
			convert.pad = buildButtonGrid(key -> handleConvertInput(key));
			convert.root.addView(convert.pad);
			yield true;
		}
		case Pi, None, Num0, Num1, Num2, Num3, Num4, Num5, Num6, Num7, Num8, Num9, Add, Sub, Mul, Div, Equals, LPar, Rpar->{
			if (DIGIT_TOKENS.contains(bkind)) {
				String digit = buttonStr(bkind);

				convert.inp.setText(
					current.equals("0") ? digit : current + digit
				);
			}
			yield true;
		}
		};
		if (wasShifted){
			state.shifted = false;
			convert.root.removeView(convert.pad);
			convert.pad = buildButtonGrid(key -> handleConvertInput(key));
			convert.root.addView(convert.pad);
		}
	}

	void doConversion() {
		// TODO: implement conversion logic
	}

	String tokensToString(List<ButtonKind> tokens) {
		StringBuilder sb = new StringBuilder();

		for (ButtonKind token : tokens) {
			sb.append(buttonStr(token));
		}

		return sb.toString();
	}

	String buttonStr(ButtonKind buttonKind) {
		String ret = switch (buttonKind) {
		case Equals ->
			"=";
		case Backspace ->
			"<-";
		case Add ->
			"+";
		case Sub ->
			"-";
		case Mul ->
			"*";
		case Div ->
			"/";
		case Dot ->
			".";
		case Clear ->
			"C";
		case Num0 ->
			"0";
		case Num1 ->
			"1";
		case Num2 ->
			"2";
		case Num3 ->
			"3";
		case Num4 ->
			"4";
		case Num5 ->
			"5";
		case Num6 ->
			"6";
		case Num7 ->
			"7";
		case Num8 ->
			"8";
		case Num9 ->
			"9";
		case LPar ->
			"(";
		case Rpar ->
			")";
		case Shift ->
			"S";
		case Pi ->
			"π";
		case None ->
			"unknown";
		};
		return ret;
	}

	void updateCalcDisplays() {
		calc.inp.setText(tokensToString(state.tokens));
		calc.res.setText(
			state.strResult.isEmpty() ? "0" : state.strResult
		);
	}

	void handleInput(ButtonKind bkind) {
		state.allowFallback = true;

		boolean exhaust = switch (bkind) {
		case Clear ->{
			state.tokens.clear();
			yield true;
		}
		case Equals ->{
			state.allowFallback = false;
			yield true;
		}
		case Backspace ->{
			if (!state.tokens.isEmpty()) {
				state.tokens.remove(state.tokens.size() - 1);
			}
			yield true;
		}
		case None,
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
		     Div,
		     Dot,
		     LPar,
		     Rpar,
		     Pi,
		     Shift ->{
			state.tokens.add(bkind);
			yield true;
		}
		};

		calculate();
		updateCalcDisplays();
	}

	void calculate() {
		if (state.tokens.isEmpty()) {
			state.strResult = "";
			return;
		}
		var p = new Parser();
		p.tok.data = state.tokens;
		nextButton(p.tok);
		advanceToken(p);
		try {
			UnifiedReal result = evaluate(p);
			expectToken(p,TokenKind.Eof);
			if (result != null) {
				state.strResult = result.toStringTruncated(10);
			}
		} catch (RuntimeException e) {
			if (p.errorCount > 0){
				state.strResult = p.error;
			} else {
				StringBuilder sb = new StringBuilder();
				sb.append("Exception: ");
				for (var st : e.getStackTrace()){
					sb.append(st);
					sb.append("\n");
				}
				state.strResult = sb.toString();
			}
		}

		state.tpos = 0;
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
	ButtonKind nextButton(Tokenizer t){
		t.offset += 1;
		if (t.offset < t.data.size()){
			t.bk = t.data.get(t.offset);
		} else {
			t.bk = ButtonKind.None;
		}
		return t.bk;
	}
	Token getToken(Tokenizer t){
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

	UnifiedReal addSub(Parser p) {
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

	UnifiedReal mulDiv(Parser p) {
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

	
	UnifiedReal unaryOrParen(Parser p) {
		if (p.curr.kind == TokenKind.Sub) {
			advanceToken(p);
			UnifiedReal inner = unaryOrParen(p);
			if (inner == null) return null;
			return inner.negate();
		}

		return parenOrDot(p);
	}
	Token expectToken(Parser p, TokenKind kind){
		if (p.curr.kind != kind){
			p.errorCount += 1;
			p.error = "expected " + kind + " at " + p.curr.offset + " got " + p.curr.kind;
		}
		return advanceToken(p);
	}
	Token advanceToken(Parser p){
		p.prev = p.curr;
		p.curr = getToken(p.tok);
		return p.curr;
	}
	String numToString(Token num){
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
	UnifiedReal dotOrNum(Parser p){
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
	UnifiedReal parenOrDot(Parser p) {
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

	Character toDigit(ButtonKind button) {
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

	

	UnifiedReal evaluate(Parser p) {
		UnifiedReal result = addSub(p);
		return result;
	}

	int dp(int px) {
		return (int) (px * getResources().getDisplayMetrics().density);
	}
}
