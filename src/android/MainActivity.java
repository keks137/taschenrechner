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
import core.Core;
import core.Parser;

class ThemeColors {
	int col;
	int text;

	ThemeColors(int col, int text) {
		this.col = col;
		this.text = text;
	}
}

enum UIKind {
	BACKGROUND,
	RES_DISPLAY,
	IN_DISPLAY,
	BUT_NUM,
	BUT_OP,
	BUT_AC,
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



class CalcState {
	Mode mode = Mode.CALC;
	String strResult = "";
	ArrayList<Core.ButtonKind> tokens = new ArrayList<>();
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
	static Core.ButtonKind[] BUTTON_LAYOUT = {
		Core.ButtonKind.None,
		Core.ButtonKind.None,
		Core.ButtonKind.None,
		Core.ButtonKind.None,
		Core.ButtonKind.Shift,
		Core.ButtonKind.Num7,
		Core.ButtonKind.Num8,
		Core.ButtonKind.Num9,
		Core.ButtonKind.Add,
		Core.ButtonKind.Sub,
		Core.ButtonKind.Num4,
		Core.ButtonKind.Num5,
		Core.ButtonKind.Num6,
		Core.ButtonKind.Mul,
		Core.ButtonKind.Div,
		Core.ButtonKind.Num1,
		Core.ButtonKind.Num2,
		Core.ButtonKind.Num3,
		Core.ButtonKind.LPar,
		Core.ButtonKind.Rpar,
		Core.ButtonKind.Clear,
		Core.ButtonKind.Num0,
		Core.ButtonKind.Dot,
		Core.ButtonKind.Backspace,
		Core.ButtonKind.Equals,
	};
	static Core.ButtonKind[] SHIFTED_LAYOUT = {
		Core.ButtonKind.None,
		Core.ButtonKind.None,
		Core.ButtonKind.None,
		Core.ButtonKind.None,
		Core.ButtonKind.Shift,
		Core.ButtonKind.Num9,
		Core.ButtonKind.Num9,
		Core.ButtonKind.Num9,
		Core.ButtonKind.Add,
		Core.ButtonKind.Sub,
		Core.ButtonKind.Num4,
		Core.ButtonKind.Num5,
		Core.ButtonKind.Num6,
		Core.ButtonKind.Mul,
		Core.ButtonKind.Div,
		Core.ButtonKind.Num1,
		Core.ButtonKind.Num2,
		Core.ButtonKind.Num3,
		Core.ButtonKind.LPar,
		Core.ButtonKind.Rpar,
		Core.ButtonKind.Clear,
		Core.ButtonKind.Num0,
		Core.ButtonKind.Pi,
		Core.ButtonKind.Backspace,
		Core.ButtonKind.Equals,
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
		void onClick(Core.ButtonKind bkind);
	}

	GridLayout buildButtonGrid(BKClickListener onClick) {
		GridLayout grid = new GridLayout(this);
		grid.setRowCount(5);
		grid.setColumnCount(5);

		Core.ButtonKind[] layout = state.shifted ? SHIFTED_LAYOUT : BUTTON_LAYOUT;
		for (Core.ButtonKind bkind : layout) {
			grid.addView(makeButton(bkind, onClick));
		}

		return grid;
	}

	Button makeButton(Core.ButtonKind bkind, BKClickListener onClick) {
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

	void handleCalcInput(Core.ButtonKind bkind) {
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

	void handleConvertInput(Core.ButtonKind bkind) {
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
			if (bkind.ordinal() >= Core.ButtonKind.Num0.ordinal() && bkind.ordinal() <= Core.ButtonKind.Num9.ordinal()) {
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

	String tokensToString(List<Core.ButtonKind> tokens) {
		StringBuilder sb = new StringBuilder();

		for (Core.ButtonKind token : tokens) {
			sb.append(buttonStr(token));
		}

		return sb.toString();
	}

	String buttonStr(Core.ButtonKind buttonKind) {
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

	void handleInput(Core.ButtonKind bkind) {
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
		case None -> true;// noop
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
		Core.nextButton(p.tok);
		Core.advanceToken(p);
		try {
			UnifiedReal result = Core.evaluate(p);
			Core.expectToken(p,Core.TokenKind.Eof);
			if (result != null) {
				state.strResult = result.toStringTruncated(10);
			}
			if (p.errorCount > 0){
				state.strResult = p.error;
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
	

	int dp(int px) {
		return (int) (px * getResources().getDisplayMetrics().density);
	}
}
