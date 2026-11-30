import com.facebook.ktfmt.format.Formatter;
import com.facebook.ktfmt.format.FormattingOptions;
import com.facebook.ktfmt.format.Parser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.jetbrains.kotlin.com.intellij.psi.PsiComment;
import org.jetbrains.kotlin.com.intellij.psi.PsiElement;
import org.jetbrains.kotlin.com.intellij.psi.PsiWhiteSpace;
import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil;
import org.jetbrains.kotlin.lexer.KtTokens;
import org.jetbrains.kotlin.psi.*;

public final class FormatKotlinArguments {
    private static final String MARKER = "__DOGLYAD_ARGUMENT_BREAK_8d67c15a__";
    private static final FormattingOptions OPTIONS = Formatter.KOTLINLANG_FORMAT.copy(
        100, 4, 4, Formatter.KOTLINLANG_FORMAT.getTrailingCommaManagementStrategy(), false, false);

    private FormatKotlinArguments() {}

    private static boolean isEligible(PsiElement element) {
        if (PsiTreeUtil.getParentOfType(element, KtStringTemplateExpression.class) != null) return false;
        if (element instanceof KtValueArgumentList list) return !list.getArguments().isEmpty();
        if (element instanceof KtParameterList list) {
            return list.getLeftParenthesis() != null && !list.getParameters().isEmpty()
                && !(list.getParent() instanceof KtFunctionType);
        }
        return false;
    }

    private static PsiElement trailingComma(PsiElement element) {
        if (element instanceof KtValueArgumentList list) return list.getTrailingComma();
        if (element instanceof KtParameterList list) return list.getTrailingComma();
        return null;
    }

    private static void addBreak(TreeMap<Integer, String> edits, String source,
                                 int offset, int nextOffset, String prefix) {
        String gap = source.substring(offset, nextOffset);
        if (gap.stripLeading().startsWith("//")) {
            if (!prefix.isEmpty()) edits.put(offset, prefix);
            return;
        }
        String whitespace = gap.substring(0, gap.length() - gap.stripLeading().length());
        edits.put(offset, prefix + " // " + MARKER + (whitespace.contains("\n") ? "" : "\n"));
    }

    private static void wrap(PsiElement element, String source, TreeMap<Integer, String> edits) {
        if (!isEligible(element)) return;
        PsiElement left;
        PsiElement right;
        List<? extends PsiElement> items;
        if (element instanceof KtValueArgumentList list) {
            left = list.getLeftParenthesis(); right = list.getRightParenthesis(); items = list.getArguments();
        } else {
            KtParameterList list = (KtParameterList) element;
            left = list.getLeftParenthesis(); right = list.getRightParenthesis(); items = list.getParameters();
        }
        if (left == null || right == null) throw new IllegalArgumentException("Incomplete argument list");
        addBreak(edits, source, left.getTextRange().getEndOffset(), items.get(0).getTextRange().getStartOffset(), "");
        for (int index = 0; index < items.size(); index++) {
            PsiElement item = items.get(index);
            PsiElement next = index + 1 < items.size() ? items.get(index + 1) : right;
            PsiElement comma = item.getNextSibling();
            while (comma instanceof PsiWhiteSpace || comma instanceof PsiComment) comma = comma.getNextSibling();
            boolean isComma = comma != null && comma.getNode().getElementType() == KtTokens.COMMA;
            if (!isComma && index + 1 < items.size()) throw new IllegalArgumentException("Missing argument comma");
            int offset = (isComma ? comma : item).getTextRange().getEndOffset();
            addBreak(edits, source, offset, next.getTextRange().getStartOffset(), isComma ? "" : ",");
        }
    }

    private static void fingerprint(PsiElement element, List<String> tokens, List<String> comments) {
        if (element instanceof PsiWhiteSpace) return;
        if (element instanceof PsiComment) { comments.add(element.getText()); return; }
        if (element == trailingComma(element.getParent())) return;
        if (element.getFirstChild() == null) {
            tokens.add(element.getNode().getElementType() + ":" + element.getText());
        } else {
            for (PsiElement child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
                fingerprint(child, tokens, comments);
            }
        }
    }

    private static void verify(String before, String after) {
        List<String> beforeTokens = new ArrayList<>(), afterTokens = new ArrayList<>();
        List<String> beforeComments = new ArrayList<>(), afterComments = new ArrayList<>();
        fingerprint(Parser.INSTANCE.parse(before), beforeTokens, beforeComments);
        fingerprint(Parser.INSTANCE.parse(after), afterTokens, afterComments);
        Collections.sort(beforeComments); Collections.sort(afterComments);
        if (!beforeTokens.equals(afterTokens) || !beforeComments.equals(afterComments)) {
            throw new IllegalStateException("Formatting changed Kotlin tokens or comments");
        }
        KtFile parsed = Parser.INSTANCE.parse(after);
        for (PsiElement element : PsiTreeUtil.findChildrenOfAnyType(parsed, KtValueArgumentList.class, KtParameterList.class)) {
            if (!isEligible(element)) continue;
            if (trailingComma(element) == null) throw new IllegalStateException("Missing trailing comma: " + element.getText());
            List<? extends PsiElement> items = element instanceof KtValueArgumentList list
                ? list.getArguments() : ((KtParameterList) element).getParameters();
            for (PsiElement item : items) {
                int start = item.getTextRange().getStartOffset();
                PsiElement previous = item.getPrevSibling();
                while (previous instanceof PsiWhiteSpace || previous instanceof PsiComment) {
                    previous = previous.getPrevSibling();
                }
                if (previous == null || !after.substring(previous.getTextRange().getEndOffset(), start).contains("\n")) {
                    throw new IllegalStateException("Argument does not start on a new line: " + element.getText());
                }
            }
        }
    }

    static String format(String source, boolean isKotlinScript) throws Exception {
        if (source.contains(MARKER)) throw new IllegalArgumentException("Reserved formatter marker in source");
        String baseline = Formatter.format(OPTIONS, source);
        if (isKotlinScript) return baseline;
        KtFile file = Parser.INSTANCE.parse(baseline);
        TreeMap<Integer, String> edits = new TreeMap<>();
        for (PsiElement element : PsiTreeUtil.findChildrenOfAnyType(file, KtValueArgumentList.class, KtParameterList.class)) {
            wrap(element, baseline, edits);
        }
        StringBuilder annotated = new StringBuilder(baseline);
        for (Map.Entry<Integer, String> edit : edits.descendingMap().entrySet()) {
            annotated.insert(edit.getKey(), edit.getValue());
        }
        String output = Formatter.format(OPTIONS, annotated.toString())
            .replaceAll("[ \\t]*// " + MARKER, "");
        TreeMap<Integer, String> commas = new TreeMap<>();
        for (PsiElement element : PsiTreeUtil.findChildrenOfAnyType(Parser.INSTANCE.parse(output), KtValueArgumentList.class, KtParameterList.class)) {
            if (!isEligible(element) || trailingComma(element) != null) continue;
            List<? extends PsiElement> items = element instanceof KtValueArgumentList list
                ? list.getArguments() : ((KtParameterList) element).getParameters();
            commas.put(items.get(items.size() - 1).getTextRange().getEndOffset(), ",");
        }
        StringBuilder completed = new StringBuilder(output);
        for (Map.Entry<Integer, String> comma : commas.descendingMap().entrySet()) completed.insert(comma.getKey(), comma.getValue());
        output = completed.toString();
        verify(baseline, output);
        return output;
    }

    public static void main(String[] arguments) throws Exception {
        if (arguments.length == 1 && arguments[0].equals("--stdin")) {
            System.out.print(format(new String(System.in.readAllBytes(), StandardCharsets.UTF_8), false));
            return;
        }
        boolean isCheck = arguments.length > 0 && arguments[0].equals("--check");
        Map<Path, String> updates = new TreeMap<>();
        int count = 0;
        for (int index = isCheck ? 1 : 0; index < arguments.length; index++) {
            Path path = Path.of(arguments[index]);
            String source = Files.readString(path);
            String result;
            try { result = format(source, path.toString().endsWith(".kts")); }
            catch (Exception error) { throw new IllegalStateException(path + ": " + error.getMessage(), error); }
            if (!source.equals(result)) updates.put(path, result);
            count++;
        }
        for (Map.Entry<Path, String> update : updates.entrySet()) {
            if (isCheck) System.err.println("Needs Kotlin argument formatting: " + update.getKey());
            else Files.writeString(update.getKey(), update.getValue());
        }
        System.out.println("Kotlin formatting: " + updates.size() + "/" + count + (isCheck ? " need changes" : " formatted"));
        if (isCheck && !updates.isEmpty()) System.exit(1);
    }
}
