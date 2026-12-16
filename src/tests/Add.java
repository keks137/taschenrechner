package tests;
import core.Core;
import core.Parser;
import java.util.ArrayList;
import calculator2.UnifiedReal;
public class Add{
	public static void main(String[] args){
		var p = new Parser();
		p.tok.data = new ArrayList<>();
		p.tok.data.add(Core.ButtonKind.Num9);
		Core.nextButton(p.tok);
		Core.advanceToken(p);
		try {
			UnifiedReal result = Core.evaluate(p);
			Core.expectToken(p,Core.TokenKind.Eof);
			if (result != null) {
				System.out.println(result.toStringTruncated(10));
			}
		} catch (RuntimeException e) {
			if (p.errorCount > 0){
				System.err.println(p.error);
			} else {
				StringBuilder sb = new StringBuilder();
				sb.append("Exception: ");
				for (var st : e.getStackTrace()){
					sb.append(st);
					sb.append("\n");
				}
				System.err.println(sb.toString());
			}
		}
	}
}
