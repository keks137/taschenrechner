package bubble.keks.taschenrechner;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.shapes.Shape;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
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

class BaseUnit {
	//these are all the exponents, so a meter would be meter = 1 and everything else = 0 and meters/second would be meters = 1 and seconds = -1
	byte meters;
	byte seconds;
	byte kelvin;

	BaseUnit(byte meters, byte seconds, byte kelvin) {
		this.meters = meters;
		this.seconds = seconds;
		this.kelvin = kelvin;
	}

	public boolean equals(BaseUnit other) {
		boolean ret = false;
		if (this.meters == other.meters && this.seconds == other.seconds) {
			ret = true;
		}
		return ret;
	}
}

class Unit {
	String name;
	BaseUnit base;
	UnifiedReal factor;
	UnifiedReal offset = UnifiedReal.ZERO;

	Unit(String name, BaseUnit base, UnifiedReal factor) {
		this.name = name;
		this.base = base;
		this.factor = factor;
	}

	Unit(String name, BaseUnit base, UnifiedReal factor, UnifiedReal offset) {
		this(name, base, factor);
		this.offset = offset;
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

	ConvertViews(
		LinearLayout root,
		TextView inp,
		TextView res,
		GridLayout pad,
		Spinner fromUnit,
		Spinner toUnit
	) {
		this.root = root;
		this.inp = inp;
		this.res = res;
		this.pad = pad;
		this.fromUnit = fromUnit;
		this.toUnit = toUnit;
	}
}

enum Mode {CALC, CONVERT}


public class MainActivity extends Activity {
	static Theme CWELT_THEME = new Theme(new ThemeColors(Color.parseColor("#000000"), Color.parseColor("#FEED01")), new ThemeColors(Color.parseColor("#000000"), Color.parseColor("#FEED01")), new ThemeColors(Color.parseColor("#000000"), Color.parseColor("#FEED01")), new ThemeColors(Color.parseColor("#FEED01"), Color.parseColor("#000000")), new ThemeColors(Color.parseColor("#5F5F5F"), Color.parseColor("#FEED01")), new ThemeColors(Color.parseColor("#DBDBDB"), Color.parseColor("#000000")));
	static Core.ButtonKind[] BUTTON_LAYOUT = {
		Core.ButtonKind.Swap,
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
		Core.ButtonKind.Swap,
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
	ArrayList<Unit> units = new ArrayList<>();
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
		units.add(new Unit("Meter", new BaseUnit((byte) 1, (byte) 0, (byte) 0), UnifiedReal.ONE));
		units.add(new Unit("Centimeter", new BaseUnit((byte) 1, (byte) 0, (byte) 0), new UnifiedReal(CR.valueOf("0.01", Core.base))));
		units.add(new Unit("Millimeter", new BaseUnit((byte) 1, (byte) 0, (byte) 0), new UnifiedReal(CR.valueOf("0.001", Core.base))));
		units.add(new Unit("Mile", new BaseUnit((byte) 1, (byte) 0, (byte) 0), new UnifiedReal(CR.valueOf("1609.344", Core.base))));
		units.add(new Unit("Foot", new BaseUnit((byte) 1, (byte) 0, (byte) 0), new UnifiedReal(CR.valueOf("0.3048", Core.base))));
		units.add(new Unit("Inch", new BaseUnit((byte) 1, (byte) 0, (byte) 0), new UnifiedReal(CR.valueOf("0.0254", Core.base))));
		units.add(new Unit("Meter²", new BaseUnit((byte) 2, (byte) 0, (byte) 0), UnifiedReal.ONE));
		units.add(new Unit("Meter³", new BaseUnit((byte) 3, (byte) 0, (byte) 0), UnifiedReal.ONE));
		units.add(new Unit("Liter", new BaseUnit((byte) 3, (byte) 0, (byte) 0), new UnifiedReal(CR.valueOf("0.001", Core.base))));
		units.add(new Unit("Milliliter", new BaseUnit((byte) 3, (byte) 0, (byte) 0), new UnifiedReal(CR.valueOf("0.000001", Core.base))));
		units.add(new Unit("Gallon (US)", new BaseUnit((byte) 3, (byte) 0, (byte) 0), new UnifiedReal(CR.valueOf("0.0037854117", Core.base))));
		units.add(new Unit("Kelvin", new BaseUnit((byte) 0, (byte) 0, (byte) 1), UnifiedReal.ONE));
		units.add(new Unit("Celsius", new BaseUnit((byte) 0, (byte) 0, (byte) 1), UnifiedReal.ONE, new UnifiedReal(CR.valueOf("273.15", Core.base))));
		var fahrenheitFactor = new UnifiedReal(CR.valueOf(5)).divide(new UnifiedReal(CR.valueOf(9)));
		units.add(new Unit("Fahrenheit", new BaseUnit((byte) 0, (byte) 0, (byte) 1), fahrenheitFactor, fahrenheitFactor.multiply(new UnifiedReal(CR.valueOf("459.67", Core.base))))); // 5/9(x + 459.67)

		convert = buildConvertScreen();
		setupUnitSpinners();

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
		input.setTextIsSelectable(true);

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


	android.graphics.drawable.Drawable createSpinnerBackground() {
		android.graphics.drawable.GradientDrawable bg =
			new android.graphics.drawable.GradientDrawable();
		bg.setColor(theme.butAction.col);
		Drawable arrow = new Drawable() {
			@Override
			public void draw(Canvas canvas) {
				Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
				paint.setColor(theme.butAction.text);
				paint.setStyle(Paint.Style.FILL);

				Rect bounds = getBounds();
				Path path = new Path();

				path.moveTo(bounds.left, bounds.top);
				path.lineTo(bounds.right, bounds.top);
				path.lineTo(bounds.centerX(), bounds.bottom);
				path.close();

				canvas.drawPath(path, paint);
			}

			@Override
			public void setAlpha(int alpha) {
			}

			@Override
			public void setColorFilter(ColorFilter colorFilter) {
			}

			@Override
			@SuppressWarnings("deprecation")
			public int getOpacity() {
				return PixelFormat.TRANSLUCENT;
			}
		};
		android.graphics.drawable.LayerDrawable layer =
			new android.graphics.drawable.LayerDrawable(
				new Drawable[]{bg, arrow}
			);
		int arrowSize = dp(10);
		layer.setLayerSize(1, arrowSize, dp(6));
		layer.setLayerGravity(
			1,
			Gravity.RIGHT | Gravity.CENTER_VERTICAL
		);
		layer.setLayerInset(
			1,
			0,
			0,
			dp(14),
			0
		);
		return layer;
	}

	void setupUnitSpinners() {
		ArrayList<String> unitNames = new ArrayList<>();
		for (Unit unit : units) {
			unitNames.add(unit.name);
		}
		ArrayAdapter<String> adapter = new ArrayAdapter<String>(
			this,
			android.R.layout.simple_spinner_item,
			unitNames
		) {
			@Override
			public View getView(
				int position,
				View convertView,
				ViewGroup parent
			) {
				TextView view = (TextView) super.getView(
					position,
					convertView,
					parent
				);
				view.setTextColor(theme.butAction.text);
				view.setTextSize(18f);
				return view;
			}

			@Override
			public View getDropDownView(
				int position,
				View convertView,
				ViewGroup parent
			) {
				TextView view = (TextView) super.getDropDownView(
					position,
					convertView,
					parent
				);
				view.setTextColor(theme.butAction.text);
				view.setTextSize(18f);
				view.setPadding(
					dp(16),
					dp(12),
					dp(16),
					dp(12)
				);
				view.setBackgroundColor(theme.butAction.col);
				return view;
			}
		};
		adapter.setDropDownViewResource(
			android.R.layout.simple_spinner_dropdown_item
		);
		convert.fromUnit.setAdapter(adapter);
		convert.toUnit.setAdapter(adapter);
		convert.fromUnit.setSelection(0);
		convert.toUnit.setSelection(1);
		AdapterView.OnItemSelectedListener listener =
			new AdapterView.OnItemSelectedListener() {
				@Override
				public void onItemSelected(
					AdapterView<?> parent,
					View view,
					int position,
					long id
				) {
					doConversion();
					convert.res.setText(state.strResult.isEmpty() ? "0" : state.strResult);
				}

				@Override
				public void onNothingSelected(AdapterView<?> parent) {
				}
			};
		convert.fromUnit.setOnItemSelectedListener(listener);
		convert.toUnit.setOnItemSelectedListener(listener);
	}

	ConvertViews buildConvertScreen() {
		TextView input = new TextView(this);
		input.setText("0");
		input.setTextSize(32f);
		input.setTextColor(theme.inDisplay.text);
		input.setGravity(Gravity.END);
		input.setPadding(dp(16), dp(24), dp(16), dp(8));
		input.setTextIsSelectable(true);

		TextView result = new TextView(this);
		result.setText("0");
		result.setTextSize(48f);
		result.setTextColor(theme.resDisplay.text);
		result.setGravity(Gravity.END);
		result.setPadding(dp(16), dp(32), dp(16), dp(16));
		result.setTextIsSelectable(true);


		Spinner fromUnit = new Spinner(this);
		Spinner toUnit = new Spinner(this);
		fromUnit.setBackground(createSpinnerBackground());
		toUnit.setBackground(createSpinnerBackground());
		fromUnit.setPadding(
			dp(12),
			0,
			dp(32),
			0
		);
		toUnit.setPadding(
			dp(12),
			0,
			dp(32),
			0
		);

		LinearLayout unitRow = new LinearLayout(this);
		unitRow.setOrientation(LinearLayout.HORIZONTAL);
		unitRow.setWeightSum(2f);
		LinearLayout.LayoutParams fromParams = new LinearLayout.LayoutParams(0, dp(48), 1f);
		LinearLayout.LayoutParams toParams = new LinearLayout.LayoutParams(0, dp(48), 1f);
		fromParams.rightMargin = dp(6);
		toParams.leftMargin = dp(6);
		fromUnit.setLayoutParams(fromParams);
		toUnit.setLayoutParams(toParams);
		unitRow.addView(fromUnit);
		unitRow.addView(toUnit);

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
			root, input, result, pad, fromUnit, toUnit
		);
	}

	// TODO: replace with shift being on until anything is pressed in the shifted keyboard
	void toggleShift() {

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
			case Equals,
			     Clear,
			     Backspace,
			     Swap,
			     Shift -> {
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
			     Pi -> {
				bgColor = theme.butNumber.col;
				textColor = theme.butNumber.text;
				yield true;
			}
			case None -> {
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
			     Rpar -> {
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
			doConversion();
			convert.res.setText(state.strResult.isEmpty() ? "0" : state.strResult);
		} else {
			calc.inp.setText(tokensToString(state.tokens));
			calculate();
			calc.res.setText(state.strResult.isEmpty() ? "0" : state.strResult);
		}
	}

	void handleCalcInput(Core.ButtonKind bkind) {
		boolean wasShifted = state.shifted;
		boolean exhaust = switch (bkind) {
			case Clear -> {
				state.tokens.clear();
				yield true;
			}
			case Swap -> {
				// TODO:
				yield true;
			}
			case Equals -> {
				yield true;
			}
			case Backspace -> {
				// TODO: update along with Left Right
				if (!state.tokens.isEmpty()) {
					state.tokens.remove(state.tokens.size() - 1);
				}
				yield true;
			}
			case Shift -> {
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
			     Rpar -> {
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
		boolean wasShifted = state.shifted;

		boolean exhaust = switch (bkind) {
			case Clear -> {
				state.tokens.clear();
				yield true;
			}
			case Swap -> {
				// TODO:
				yield true;
			}
			case Equals -> {
				yield true;
			}
			case Backspace -> {
				if (!state.tokens.isEmpty()) {
					state.tokens.remove(state.tokens.size() - 1);
				}
				yield true;
			}
			case Shift -> {
				state.shifted = true;
				convert.root.removeView(convert.pad);
				convert.pad = buildButtonGrid(
					key -> handleConvertInput(key)
				);
				convert.root.addView(convert.pad);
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
			     Rpar -> {
				state.tokens.add(bkind);
				yield true;
			}
		};

		convert.inp.setText(tokensToString(state.tokens));
		doConversion();
		convert.res.setText(state.strResult.isEmpty() ? "0" : state.strResult);

		if (wasShifted) {
			state.shifted = false;
			convert.root.removeView(convert.pad);
			convert.pad = buildButtonGrid(
				key -> handleConvertInput(key)
			);
			convert.root.addView(convert.pad);
		}
	}

	void doConversion() {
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
			Core.expectToken(p, Core.TokenKind.Eof);
			// TODO: fallback + visual notifier that it *is* a fallback
			if (result != null) {
				Unit from = units.get(
					convert.fromUnit.getSelectedItemPosition()
				);
				var to = units.get(
					convert.toUnit.getSelectedItemPosition()
				);
				if (from.base.equals(to.base)) {
					UnifiedReal converted = result.multiply(from.factor).add(from.offset).subtract(to.offset).divide(to.factor);
					state.strResult = converted.toStringTruncated(10);
				} else {
					state.strResult = "E: units not compatible";
				}
			}
			if (p.errorCount > 0) {
				state.strResult = p.error;
			}
		} catch (RuntimeException e) {
			if (p.errorCount > 0) {
				state.strResult = p.error;
			} else {
				StringBuilder sb = new StringBuilder();
				sb.append("E: ");
				for (var st : e.getStackTrace()) {
					sb.append(st);
					sb.append("\n");
				}
				state.strResult = sb.toString();
			}
		}
		state.tpos = 0;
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
			case Equals -> "=";
			case Backspace -> "<-";
			case Add -> "+";
			case Sub -> "-";
			case Mul -> "*";
			case Div -> "/";
			case Dot -> ".";
			case Clear -> "C";
			case Num0 -> "0";
			case Num1 -> "1";
			case Num2 -> "2";
			case Num3 -> "3";
			case Num4 -> "4";
			case Num5 -> "5";
			case Num6 -> "6";
			case Num7 -> "7";
			case Num8 -> "8";
			case Num9 -> "9";
			case LPar -> "(";
			case Rpar -> ")";
			case Shift -> "S";
			case Pi -> "π";
			case Swap -> "↕";
			case None -> "unknown";
		};
		return ret;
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
			Core.expectToken(p, Core.TokenKind.Eof);
			// TODO: fallback + visual notifier that it *is* a fallback
			if (result != null) {
				state.strResult = result.toStringTruncated(10);
			}
			if (p.errorCount > 0) {
				state.strResult = p.error;
			}
		} catch (RuntimeException e) {
			if (p.errorCount > 0) {
				state.strResult = p.error;
			} else {
				StringBuilder sb = new StringBuilder();
				sb.append("E: ");
				for (var st : e.getStackTrace()) {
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
