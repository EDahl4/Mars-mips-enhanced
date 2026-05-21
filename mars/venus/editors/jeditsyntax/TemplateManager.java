package mars.venus.editors.jeditsyntax;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages live template state for JEditTextArea.
 *
 * A "live template" works like IntelliJ's — after the user selects a
 * template from the popup, a skeleton is inserted into the document with
 * named placeholder fields.  The user fills each field in order by pressing
 * Tab (or Enter on the last field) and the final, correctly-formatted MIPS
 * instruction replaces the entire skeleton.
 *
 * Lifecycle
 * ---------
 *  1. PopupHelpActionListener calls TemplateManager.start() when a
 *     template-capable item is chosen.
 *  2. JEditTextArea.checkPopupCompletion() calls TemplateManager.handleTab()
 *     on every Tab/Enter key while a session is active.
 *  3. On the last field, handleTab() returns COMMIT — the caller reads
 *     buildFinalText() and replaces the skeleton span in the document.
 *  4. On Escape, the caller calls cancel(); the skeleton text is left as-is.
 *
 * Thread safety: must be called from the EDT only (same as the rest of Swing).
 */
public class TemplateManager {

    // -----------------------------------------------------------------------
    // Inner types
    // -----------------------------------------------------------------------

    /** Describes one editable field inside a template skeleton. */
    public static class TemplateField {
        /** Human-readable label shown in the skeleton, e.g. "dest". */
        public final String label;
        /** Placeholder text inserted verbatim into the document, e.g. "<dest>". */
        public final String placeholder;

        public TemplateField(String label) {
            this.label = label;
            this.placeholder = "<" + label + ">";
        }
    }

    /**
     * Full description of a MIPS live template.
     *
     * Example for the ADD instruction:
     *   mnemonic   = "add"
     *   skeleton   = "add <dest>, <op1>, <op2>"
     *   finalFormat= "add %s, %s, %s"   (String.format-style, one %s per field)
     *   fields     = [dest, op1, op2]
     */
    public static class LiveTemplate {
        public final String mnemonic;
        /** Text inserted into the editor when the template is triggered. */
        public final String skeleton;
        /**
         * String.format pattern used to build the committed text.
         * Must contain exactly as many %s tokens as there are fields.
         */
        public final String finalFormat;
        public final List<TemplateField> fields;

        public LiveTemplate(String mnemonic, String skeleton,
                            String finalFormat, List<TemplateField> fields) {
            this.mnemonic   = mnemonic;
            this.skeleton   = skeleton;
            this.finalFormat = finalFormat;
            this.fields     = fields;
        }
    }

    /** Return value from handleTab(). */
    public enum TabResult {
        /** Moved to the next field; caller should update the selection. */
        ADVANCED,
        /** Last field was confirmed; caller should commit and end the session. */
        COMMIT,
        /** No active session — let normal Tab handling proceed. */
        NOT_ACTIVE
    }

    // -----------------------------------------------------------------------
    // Built-in template registry
    // -----------------------------------------------------------------------

    private static final List<LiveTemplate> REGISTRY = new ArrayList<>();

    static {
        // R-type arithmetic
        register("add",  "add  <dest>, <op1>, <op2>",  "add  %s, %s, %s",  "dest", "op1", "op2");
        register("addu", "addu <dest>, <op1>, <op2>",  "addu %s, %s, %s",  "dest", "op1", "op2");
        register("sub",  "sub  <dest>, <op1>, <op2>",  "sub  %s, %s, %s",  "dest", "op1", "op2");
        register("subu", "subu <dest>, <op1>, <op2>",  "subu %s, %s, %s",  "dest", "op1", "op2");
        register("mul",  "mul  <dest>, <op1>, <op2>",  "mul  %s, %s, %s",  "dest", "op1", "op2");
        register("and",  "and  <dest>, <op1>, <op2>",  "and  %s, %s, %s",  "dest", "op1", "op2");
        register("or",   "or   <dest>, <op1>, <op2>",  "or   %s, %s, %s",  "dest", "op1", "op2");
        register("xor",  "xor  <dest>, <op1>, <op2>",  "xor  %s, %s, %s",  "dest", "op1", "op2");
        register("nor",  "nor  <dest>, <op1>, <op2>",  "nor  %s, %s, %s",  "dest", "op1", "op2");
        register("slt",  "slt  <dest>, <op1>, <op2>",  "slt  %s, %s, %s",  "dest", "op1", "op2");
        register("sltu", "sltu <dest>, <op1>, <op2>",  "sltu %s, %s, %s",  "dest", "op1", "op2");
        register("sll",  "sll  <dest>, <op1>, <shamt>","sll  %s, %s, %s",  "dest", "op1", "shamt");
        register("srl",  "srl  <dest>, <op1>, <shamt>","srl  %s, %s, %s",  "dest", "op1", "shamt");
        register("sra",  "sra  <dest>, <op1>, <shamt>","sra  %s, %s, %s",  "dest", "op1", "shamt");
        register("sllv", "sllv <dest>, <op1>, <op2>",  "sllv %s, %s, %s",  "dest", "op1", "op2");
        register("srlv", "srlv <dest>, <op1>, <op2>",  "srlv %s, %s, %s",  "dest", "op1", "op2");
        register("srav", "srav <dest>, <op1>, <op2>",  "srav %s, %s, %s",  "dest", "op1", "op2");

        // I-type arithmetic / logical
        register("addi",  "addi  <dest>, <src>, <imm>",  "addi  %s, %s, %s",  "dest", "src", "imm");
        register("addiu", "addiu <dest>, <src>, <imm>",  "addiu %s, %s, %s",  "dest", "src", "imm");
        register("andi",  "andi  <dest>, <src>, <imm>",  "andi  %s, %s, %s",  "dest", "src", "imm");
        register("ori",   "ori   <dest>, <src>, <imm>",  "ori   %s, %s, %s",  "dest", "src", "imm");
        register("xori",  "xori  <dest>, <src>, <imm>",  "xori  %s, %s, %s",  "dest", "src", "imm");
        register("slti",  "slti  <dest>, <src>, <imm>",  "slti  %s, %s, %s",  "dest", "src", "imm");
        register("sltiu", "sltiu <dest>, <src>, <imm>",  "sltiu %s, %s, %s",  "dest", "src", "imm");
        register("lui",   "lui   <dest>, <imm>",          "lui   %s, %s",       "dest", "imm");

        // Memory
        register("lw",  "lw  <dest>, <imm>(<base>)", "lw  %s, %s(%s)",  "dest", "imm", "base");
        register("sw",  "sw  <src>,  <imm>(<base>)", "sw  %s, %s(%s)",  "src",  "imm", "base");
        register("lh",  "lh  <dest>, <imm>(<base>)", "lh  %s, %s(%s)",  "dest", "imm", "base");
        register("lhu", "lhu <dest>, <imm>(<base>)", "lhu %s, %s(%s)",  "dest", "imm", "base");
        register("sh",  "sh  <src>,  <imm>(<base>)", "sh  %s, %s(%s)",  "src",  "imm", "base");
        register("lb",  "lb  <dest>, <imm>(<base>)", "lb  %s, %s(%s)",  "dest", "imm", "base");
        register("lbu", "lbu <dest>, <imm>(<base>)", "lbu %s, %s(%s)",  "dest", "imm", "base");
        register("sb",  "sb  <src>,  <imm>(<base>)", "sb  %s, %s(%s)",  "src",  "imm", "base");

        // Branches
        register("beq",  "beq  <rs>, <rt>, <label>", "beq  %s, %s, %s", "rs", "rt", "label");
        register("bne",  "bne  <rs>, <rt>, <label>", "bne  %s, %s, %s", "rs", "rt", "label");
        register("blt",  "blt  <rs>, <rt>, <label>", "blt  %s, %s, %s", "rs", "rt", "label");
        register("bgt",  "bgt  <rs>, <rt>, <label>", "bgt  %s, %s, %s", "rs", "rt", "label");
        register("ble",  "ble  <rs>, <rt>, <label>", "ble  %s, %s, %s", "rs", "rt", "label");
        register("bge",  "bge  <rs>, <rt>, <label>", "bge  %s, %s, %s", "rs", "rt", "label");
        register("bgez", "bgez <rs>, <label>",        "bgez %s, %s",     "rs", "label");
        register("bgtz", "bgtz <rs>, <label>",        "bgtz %s, %s",     "rs", "label");
        register("blez", "blez <rs>, <label>",        "blez %s, %s",     "rs", "label");
        register("bltz", "bltz <rs>, <label>",        "bltz %s, %s",     "rs", "label");

        // Jumps
        register("j",    "j    <label>",        "j    %s",       "label");
        register("jal",  "jal  <label>",        "jal  %s",       "label");
        register("jr",   "jr   <rs>",           "jr   %s",       "rs");
        register("jalr", "jalr <rs>",           "jalr %s",       "rs");

        // Multiply / divide
        register("mult",  "mult  <rs>, <rt>",  "mult  %s, %s",  "rs", "rt");
        register("multu", "multu <rs>, <rt>",  "multu %s, %s",  "rs", "rt");
        register("div",   "div   <rs>, <rt>",  "div   %s, %s",  "rs", "rt");
        register("divu",  "divu  <rs>, <rt>",  "divu  %s, %s",  "rs", "rt");
        register("mfhi",  "mfhi  <dest>",       "mfhi  %s",      "dest");
        register("mflo",  "mflo  <dest>",       "mflo  %s",      "dest");

        // Move / set
        register("move",  "move  <dest>, <src>", "move  %s, %s", "dest", "src");
        register("li",    "li    <dest>, <imm>",  "li    %s, %s", "dest", "imm");
        register("la",    "la    <dest>, <label>","la    %s, %s", "dest", "label");

        // Syscall / nop (no fields — committed immediately)
        registerNoFields("syscall", "syscall");
        registerNoFields("nop",     "nop");
    }

    // -----------------------------------------------------------------------
    // Registry helpers
    // -----------------------------------------------------------------------

    /** Register a template with one or more field labels. */
    private static void register(String mnemonic, String skeleton,
                                 String finalFormat, String... fieldLabels) {
        List<TemplateField> fields = new ArrayList<>();
        for (String label : fieldLabels) {
            fields.add(new TemplateField(label));
        }
        REGISTRY.add(new LiveTemplate(mnemonic, skeleton, finalFormat, fields));
    }

    /** Register a no-field template (e.g. syscall, nop). */
    private static void registerNoFields(String mnemonic, String text) {
        REGISTRY.add(new LiveTemplate(mnemonic, text, text, new ArrayList<>()));
    }

    /**
     * Returns the LiveTemplate for the given mnemonic, or null if none exists.
     * Matching is case-insensitive.
     */
    public static LiveTemplate findTemplate(String mnemonic) {
        if (mnemonic == null) return null;
        String lower = mnemonic.trim().toLowerCase();
        for (LiveTemplate t : REGISTRY) {
            if (t.mnemonic.equals(lower)) return t;
        }
        return null;
    }

    // -----------------------------------------------------------------------
    // Active session state
    // -----------------------------------------------------------------------

    private LiveTemplate activeTemplate = null;
    /** Document offset where the skeleton starts (inclusive). */
    private int skeletonStart = -1;
    /** Document offset just past the last char of the skeleton (exclusive). */
    private int skeletonEnd   = -1;
    /** Index of the field currently being edited (0-based). */
    private int currentField  = 0;
    /** Values entered so far, one per field (grows as user tabs through). */
    private final List<String> collectedValues = new ArrayList<>();

    // -----------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------

    /** @return true if a template session is currently active. */
    public boolean isActive() {
        return activeTemplate != null;
    }

    /**
     * Starts a new template session.
     *
     * @param template      The template to use.
     * @param insertionPoint Document offset immediately after the mnemonic
     *                       (where the skeleton will be inserted, replacing
     *                       whatever text is currently selected/typed).
     */
    public void start(LiveTemplate template, int insertionPoint) {
        cancel(); // clear any previous session
        activeTemplate  = template;
        skeletonStart   = insertionPoint;
        skeletonEnd     = insertionPoint + template.skeleton.length();
        currentField    = 0;
        collectedValues.clear();
    }

    /**
     * Called when the skeleton has just been inserted into the document at
     * {@code skeletonStart}.  Provides the confirmed end offset so the
     * manager can keep the span up to date as the user edits inside it.
     *
     * @param end Exclusive end offset of the skeleton in the document.
     */
    public void skeletonInserted(int end) {
        skeletonEnd = end;
    }

    /**
     * Returns the document selection range [start, end) for the current field
     * placeholder, relative to the current {@code skeletonStart}.
     *
     * The caller should select this range in the editor so the user can see
     * which field is active.
     *
     * @param currentSkeletonText The text currently occupying the skeleton
     *                            span (read from the document).
     * @return int[2] = {selectionStart, selectionEnd}, or null if not found.
     */
    public int[] currentFieldRange(String currentSkeletonText) {
        if (!isActive() || currentField >= activeTemplate.fields.size()) return null;
        String placeholder = activeTemplate.fields.get(currentField).placeholder;
        int idx = currentSkeletonText.indexOf(placeholder);
        if (idx < 0) return null;
        return new int[]{ skeletonStart + idx,
                skeletonStart + idx + placeholder.length() };
    }

    /**
     * Returns the label of the currently active field, e.g. "dest".
     */
    public String currentFieldLabel() {
        if (!isActive() || currentField >= activeTemplate.fields.size()) return null;
        return activeTemplate.fields.get(currentField).label;
    }

    /**
     * Notifies the manager that the skeleton span has shifted by {@code delta}
     * characters (positive = grew, negative = shrank) due to the user typing
     * inside a field.  The manager uses this to keep {@code skeletonEnd} correct.
     */
    public void notifySkeletonGrew(int delta) {
        skeletonEnd += delta;
    }

    /**
     * Handles a Tab or Enter keypress during an active session.
     *
     * The caller must:
     *  1. Read the current field value from the document (the text that now
     *     occupies the current field's placeholder position) and pass it as
     *     {@code enteredValue}.
     *  2. Act on the return value:
     *     - ADVANCED: select the next field range via {@link #currentFieldRange}.
     *     - COMMIT:   replace the full skeleton with {@link #buildFinalText()},
     *                 then call {@link #cancel()}.
     *     - NOT_ACTIVE: impossible here, but handle for safety.
     *
     * @param enteredValue Text the user typed for the current field.
     */
    public TabResult handleTab(String enteredValue) {
        if (!isActive()) return TabResult.NOT_ACTIVE;

        // Store whatever was typed (empty string if nothing)
        String value = (enteredValue == null ? "" : enteredValue.trim());
        collectedValues.add(value);
        currentField++;

        if (currentField >= activeTemplate.fields.size()) {
            return TabResult.COMMIT;
        }
        return TabResult.ADVANCED;
    }
    private boolean isRegisterField(int fieldIndex) {
        if (activeTemplate == null || fieldIndex >= activeTemplate.fields.size()) return false;
        String label = activeTemplate.fields.get(fieldIndex).label;
        // These fields are NOT registers — everything else is
        return !label.equals("imm") && !label.equals("label") && !label.equals("shamt");
    }
    /**
     * Builds the final committed instruction text using collected field values.
     * Must only be called when {@link #handleTab} returned COMMIT.
     */
    public String buildFinalText() {
        if (activeTemplate == null) return "";
        if (activeTemplate.fields.isEmpty()) return activeTemplate.finalFormat;
        Object[] args = new Object[collectedValues.size()];
        for (int i = 0; i < collectedValues.size(); i++) {
            String val = collectedValues.get(i);
            if (isRegisterField(i) && !val.isEmpty() && !val.startsWith("$")) {
                val = "$" + val;
            }
            args[i] = val;
        }
        return String.format(activeTemplate.finalFormat, args);
    }
    /**
     * Returns the document offset where the current field's placeholder starts
     * (or where typed text starts if the placeholder was already removed).
     * Works by finding the placeholder position within the current skeleton span,
     * or falling back to where the previous field ended.
     *
     * Call this BEFORE handleTab() removes the placeholder.
     */
    public int getFieldStartInDocument(String currentSkeletonText) {
        if (!isActive() || currentField >= activeTemplate.fields.size()) return -1;
        String placeholder = activeTemplate.fields.get(currentField).placeholder;
        int idx = currentSkeletonText.indexOf(placeholder);
        if (idx >= 0) return skeletonStart + idx; // placeholder still present

        // Placeholder is gone. Find its expected position by scanning the original
        // skeleton and accounting for the offset shifts from previous field values.
        // We do this by locating the text after the previous field in the current skeleton.
        // Simpler: derive from the original skeleton where this placeholder WOULD be,
        // then add the net shift = sum(collectedValues[i].length - fields[i].placeholder.length)
        int originalOffset = 0;
        for (int i = 0; i < currentField; i++) {
            int nextPlaceholder = activeTemplate.skeleton.indexOf(
                    activeTemplate.fields.get(i).placeholder, originalOffset);
            originalOffset = nextPlaceholder + activeTemplate.fields.get(i).placeholder.length();
        }
        int thisPlaceholderOriginalOffset = activeTemplate.skeleton.indexOf(
                activeTemplate.fields.get(currentField).placeholder, originalOffset);

        // Net character shift from all previous field replacements
        int shift = 0;
        for (int i = 0; i < collectedValues.size(); i++) {
            shift += collectedValues.get(i).length()
                    - activeTemplate.fields.get(i).placeholder.length();
        }
        return skeletonStart + thisPlaceholderOriginalOffset + shift;
    }
    /**
     * Returns the skeleton start offset (document position).
     */
    public int getSkeletonStart() { return skeletonStart; }

    /**
     * Returns the exclusive skeleton end offset (document position).
     */
    public int getSkeletonEnd() { return skeletonEnd; }

    /**
     * Returns the skeleton text to be inserted for the active template.
     * The part before the first placeholder replaces the typed mnemonic;
     * the rest is appended fresh.
     */
    public String getSkeletonText() {
        return activeTemplate == null ? "" : activeTemplate.skeleton;
    }

    /**
     * Cancels any active template session without committing.
     * The skeleton text remains in the document unchanged.
     */
    public void cancel() {
        activeTemplate  = null;
        skeletonStart   = -1;
        skeletonEnd     = -1;
        currentField    = 0;
        collectedValues.clear();
    }
}