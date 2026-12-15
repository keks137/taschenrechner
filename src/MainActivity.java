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

enum BK {
	NONE,
	NUM_0,
	NUM_1,
	NUM_2,
	NUM_3,
	NUM_4,
	NUM_5,
	NUM_6,
	NUM_7,
	NUM_8,
	NUM_9,
	ADD,
	SUB,
	MUL,
	BS,
	DIV,
	DOT,
	EQ,
	CLEAR,
	LPAR,
	RPAR,
	SHIFT,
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
	List<BK> tokens = new ArrayList<>();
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
	static BK[] BUTTON_LAYOUT = {
		BK.SHIFT,
		BK.NONE,
		BK.NONE,
		BK.NONE,
		BK.NONE,
		BK.NUM_7,
		BK.NUM_8,
		BK.NUM_9,
		BK.ADD,
		BK.SUB,
		BK.NUM_4,
		BK.NUM_5,
		BK.NUM_6,
		BK.MUL,
		BK.DIV,
		BK.NUM_1,
		BK.NUM_2,
		BK.NUM_3,
		BK.LPAR,
		BK.RPAR,
		BK.CLEAR,
		BK.NUM_0,
		BK.DOT,
		BK.BS,
		BK.EQ,
	};
	static BK[] SHIFTED_LAYOUT = {
		BK.SHIFT,
		BK.NONE,
		BK.NONE,
		BK.NONE,
		BK.NONE,
		BK.NUM_9,
		BK.NUM_9,
		BK.NUM_9,
		BK.ADD,
		BK.SUB,
		BK.NUM_4,
		BK.NUM_5,
		BK.NUM_6,
		BK.MUL,
		BK.DIV,
		BK.NUM_1,
		BK.NUM_2,
		BK.NUM_3,
		BK.LPAR,
		BK.RPAR,
		BK.CLEAR,
		BK.NUM_0,
		BK.DOT,
		BK.BS,
		BK.EQ,
	};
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
		void onClick(BK bkind);
	}

	GridLayout buildButtonGrid(BKClickListener onClick) {
		GridLayout grid = new GridLayout(this);
		grid.setRowCount(5);
		grid.setColumnCount(5);

		BK[] layout = state.shifted ? SHIFTED_LAYOUT : BUTTON_LAYOUT;
		for (BK bkind : layout) {
			grid.addView(makeButton(bkind, onClick));
		}

		return grid;
	}

	Button makeButton(BK bkind, BKClickListener onClick) {
		int bgColor;
		int textColor;

		boolean exhaust = switch (bkind) {
		case EQ, CLEAR, BS, SHIFT ->{
			bgColor = theme.butAction.col;
			textColor = theme.butAction.text;
			yield true;
		}
		case NUM_0,
		     NUM_1,
		     NUM_2,
		     NUM_3,
		     NUM_4,
		     NUM_5,
		     NUM_6,
		     NUM_7,
		     NUM_8,
		     NUM_9 ->{
			bgColor = theme.butNumber.col;
			textColor = theme.butNumber.text;
			yield true;
		}
		case NONE ->{
			bgColor = theme.background.col;
			textColor = theme.background.col;
			yield true;
		}
		case ADD,
		     SUB,
		     MUL,
		     DIV,
		     DOT,
		     LPAR,
		     RPAR ->{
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

	void handleCalcInput(BK bkind) {
		state.allowFallback = true;
		boolean wasShifted = state.shifted;
		boolean exhaust = switch (bkind) {
		case CLEAR ->{
			state.tokens.clear();
			yield true;
		}
		case EQ ->{
			state.allowFallback = false;
			yield true;
		}
		case BS ->{
			if (!state.tokens.isEmpty()) {
				state.tokens.remove(state.tokens.size() - 1);
			}
			yield true;
		}
		case SHIFT ->{
			state.shifted = true;
			calc.root.removeView(calc.pad);
			calc.pad = buildButtonGrid(key -> handleCalcInput(key));
			calc.root.addView(calc.pad);
			yield true;
		}
		case NONE,
		     NUM_0,
		     NUM_1,
		     NUM_2,
		     NUM_3,
		     NUM_4,
		     NUM_5,
		     NUM_6,
		     NUM_7,
		     NUM_8,
		     NUM_9,
		     ADD,
		     SUB,
		     MUL,
		     DIV,
		     DOT,
		     LPAR,
		     RPAR ->{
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

	void handleConvertInput(BK bkind) {
		String current = convert.inp.getText().toString();

		boolean wasShifted = state.shifted;
		boolean exhaust = switch (bkind) {
		case CLEAR ->{
			convert.inp.setText("0");
			yield true;
		}
		case BS ->{
			String shortened = current.isEmpty()
				? "0"
				: current.substring(0, current.length() - 1);

			convert.inp.setText(
				shortened.isEmpty() ? "0" : shortened
			);
			yield true;
		}
		case DOT ->{
			if (!current.contains(".")) {
				convert.inp.setText(current + ".");
			}
			yield true;
		}
		case SHIFT ->{
			state.shifted = true;
			convert.root.removeView(convert.pad);
			convert.pad = buildButtonGrid(key -> handleConvertInput(key));
			convert.root.addView(convert.pad);
			yield true;
		}
		case NONE, NUM_0, NUM_1, NUM_2, NUM_3, NUM_4, NUM_5, NUM_6, NUM_7, NUM_8, NUM_9, ADD, SUB, MUL, DIV, EQ, LPAR, RPAR->{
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

	String tokensToString(List<BK> tokens) {
		StringBuilder sb = new StringBuilder();

		for (BK token : tokens) {
			sb.append(buttonStr(token));
		}

		return sb.toString();
	}

	String buttonStr(BK buttonKind) {
		String ret = switch (buttonKind) {
		case EQ ->
			"=";
		case BS ->
			"<-";
		case ADD ->
			"+";
		case SUB ->
			"-";
		case MUL ->
			"*";
		case DIV ->
			"/";
		case DOT ->
			".";
		case CLEAR ->
			"C";
		case NUM_0 ->
			"0";
		case NUM_1 ->
			"1";
		case NUM_2 ->
			"2";
		case NUM_3 ->
			"3";
		case NUM_4 ->
			"4";
		case NUM_5 ->
			"5";
		case NUM_6 ->
			"6";
		case NUM_7 ->
			"7";
		case NUM_8 ->
			"8";
		case NUM_9 ->
			"9";
		case LPAR ->
			"(";
		case RPAR ->
			")";
		case SHIFT ->
			"S";
		case NONE ->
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

	void handleInput(BK bkind) {
		state.allowFallback = true;

		boolean exhaust = switch (bkind) {
		case CLEAR ->{
			state.tokens.clear();
			yield true;
		}
		case EQ ->{
			state.allowFallback = false;
			yield true;
		}
		case BS ->{
			if (!state.tokens.isEmpty()) {
				state.tokens.remove(state.tokens.size() - 1);
			}
			yield true;
		}
		case NONE,
		     NUM_0,
		     NUM_1,
		     NUM_2,
		     NUM_3,
		     NUM_4,
		     NUM_5,
		     NUM_6,
		     NUM_7,
		     NUM_8,
		     NUM_9,
		     ADD,
		     SUB,
		     MUL,
		     DIV,
		     DOT,
		     LPAR,
		     RPAR,
		     SHIFT ->{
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

		try {
			UnifiedReal result = evaluate();

			if (result != null) {
				state.strResult = result.toStringTruncated(10);
			} else if (!state.allowFallback) {
				state.strResult = "?";
			}

		} catch (RuntimeException e) {
			state.strResult = "?";
		}

		state.tpos = 0;
	}

	BK peek() {
		if (state.tpos < 0 || state.tpos >= state.tokens.size()) {
			return null;
		}

		return state.tokens.get(state.tpos);
	}

	BK consume() {
		if (state.tpos < 0 || state.tpos >= state.tokens.size()) {
			state.tpos++;
			return null;
		}

		return state.tokens.get(state.tpos++);
	}

	UnifiedReal addSub() {
		UnifiedReal left = mulDiv();

		if (left == null) return null;

		while (true) {
			BK token = peek();

			if (token == BK.ADD) {
				consume();

				UnifiedReal right = mulDiv();
				if (right == null) return null;

				left = left.add(right);

			} else if (token == BK.SUB) {
				consume();

				UnifiedReal right = mulDiv();
				if (right == null) return null;

				left = left.subtract(right);

			} else {
				break;
			}
		}

		return left;
	}

	UnifiedReal mulDiv() {
		UnifiedReal left = unaryOrParen();

		if (left == null) return null;

		while (true) {
			BK token = peek();

			if (token == BK.MUL) {
				consume();

				UnifiedReal right = unaryOrParen();
				if (right == null) return null;

				left = left.multiply(right);

			} else if (token == BK.DIV) {
				consume();
				UnifiedReal right = unaryOrParen();
				if (right == null) return null;
				if (right.definitelyZero()) return null;
				left = left.divide(right);

			} else if (token == BK.LPAR || DIGIT_TOKENS.contains(token)) {
				// Implicit multiplication: 2(3), 2 3, etc.
				UnifiedReal right = unaryOrParen();
				if (right == null) return null;
				left = left.multiply(right);
			} else {
				break;
			}
		}

		return left;
	}

	UnifiedReal unaryOrParen() {
		if (peek() == BK.SUB) {
			consume();
			UnifiedReal inner = unaryOrParen();
			if (inner == null) return null;
			return inner.negate();
		}

		return parenOrNumber();
	}

	UnifiedReal parenOrNumber() {
		if (peek() == BK.LPAR) {
			consume();
			UnifiedReal expr = addSub();
			if (expr == null) return null;
			BK token = peek();
			if (token == BK.RPAR) {
				consume();
			} else if (token == null) {
				// Automatically close parentheses at end of input.
			} else {
				return null;
			}

			return expr;
		}

		return number();
	}

	final Set<BK> DIGIT_TOKENS = new HashSet<>(Arrays.asList(
		BK.NUM_0,
		BK.NUM_1,
		BK.NUM_2,
		BK.NUM_3,
		BK.NUM_4,
		BK.NUM_5,
		BK.NUM_6,
		BK.NUM_7,
		BK.NUM_8,
		BK.NUM_9
	));

	Character toDigit(BK button) {
		Character ret = switch (button) {
		case NUM_0 ->
			'0';
		case NUM_1 ->
			'1';
		case NUM_2 ->
			'2';
		case NUM_3 ->
			'3';
		case NUM_4 ->
			'4';
		case NUM_5 ->
			'5';
		case NUM_6 ->
			'6';
		case NUM_7 ->
			'7';
		case NUM_8 ->
			'8';
		case NUM_9 ->
			'9';
		case NONE, ADD, SUB, MUL, BS, DIV, DOT, EQ, CLEAR, LPAR, RPAR, SHIFT -> 
			'?';
		};
		return ret;
	}

	UnifiedReal number() {
		StringBuilder sb = new StringBuilder();
		boolean hasDot = false;

		while (true) {
			BK token = peek();

			if (token != null && DIGIT_TOKENS.contains(token)) {
				Character digit = toDigit(token);
				if (digit != null) {
					sb.append(digit);
				}
				consume();

			} else if (token == BK.DOT) {
				if (hasDot) break;
				hasDot = true;
				sb.append('.');
				consume();

			} else {
				break;
			}
		}

		if (sb.length() == 0 || sb.toString().equals(".")) {
			return null;
		}

		CR cr = CR.valueOf(sb.toString(), 10);
		return new UnifiedReal(cr);
	}

	UnifiedReal evaluate() {
		List<BK> tokens = state.tokens;

		UnifiedReal result = addSub();

		// Ensure all tokens were consumed.
		if (state.tpos != tokens.size()) {
			return null;
		}

		return result;
	}

	int dp(int px) {
		return (int) (px * getResources().getDisplayMetrics().density);
	}
}
