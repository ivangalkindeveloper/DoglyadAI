import Foundation
import SwiftParser
import SwiftSyntax

struct CheckInput: Decodable {
    let context: [String]
    let files: [String]
}

func typeName(type: TypeSyntax) -> String {
    if let identifier = type.as(IdentifierTypeSyntax.self) { return identifier.name.text }
    if let member = type.as(MemberTypeSyntax.self) { return member.name.text }
    if let opaque = type.as(SomeOrAnyTypeSyntax.self) { return typeName(type: opaque.constraint) }
    return type.trimmedDescription
}

func sourceModule(path: String) -> String {
    let parts = URL(fileURLWithPath: path).pathComponents
    if let index = parts.lastIndex(of: "ios"), index + 1 < parts.count {
        return parts[index + 1]
    }
    return URL(fileURLWithPath: path).deletingLastPathComponent().path
}

func storedPropertyNames(members: MemberBlockItemListSyntax) -> [String] {
    members.flatMap { member -> [String] in
        guard let property = member.decl.as(VariableDeclSyntax.self),
              !property.modifiers.contains(where: { ["static", "class"].contains($0.name.text) })
        else { return [] }
        return property.bindings.compactMap { binding in
            if let block = binding.accessorBlock {
                switch block.accessors {
                case .getter: return nil
                case let .accessors(values):
                    guard values.allSatisfy({ ["willSet", "didSet"].contains($0.accessorSpecifier.text) }) else { return nil }
                @unknown default: return nil
                }
            }
            return binding.pattern.as(IdentifierPatternSyntax.self)?.identifier.text
        }
    }
}

final class Conformances: SyntaxVisitor {
    var parents: [String: Set<String>] = [:]
    var properties: [String: [String]] = [:]
    var classModules: [String: Set<String>] = [:]
    var module = ""

    init() { super.init(viewMode: .sourceAccurate) }

    func record(name: String, clause: InheritanceClauseSyntax?) {
        parents[name, default: []].formUnion(clause?.inheritedTypes.map { typeName(type: $0.type) } ?? [])
    }

    override func visit(_ node: StructDeclSyntax) -> SyntaxVisitorContinueKind {
        record(name: node.name.text, clause: node.inheritanceClause)
        properties[node.name.text] = storedPropertyNames(members: node.memberBlock.members)
        return .visitChildren
    }

    override func visit(_ node: ClassDeclSyntax) -> SyntaxVisitorContinueKind {
        classModules[node.name.text, default: []].insert(module)
        record(name: node.name.text, clause: node.inheritanceClause)
        properties[node.name.text] = storedPropertyNames(members: node.memberBlock.members)
        return .visitChildren
    }

    override func visit(_ node: EnumDeclSyntax) -> SyntaxVisitorContinueKind {
        record(name: node.name.text, clause: node.inheritanceClause)
        return .visitChildren
    }

    override func visit(_ node: ProtocolDeclSyntax) -> SyntaxVisitorContinueKind {
        record(name: node.name.text, clause: node.inheritanceClause)
        return .visitChildren
    }

    override func visit(_ node: ExtensionDeclSyntax) -> SyntaxVisitorContinueKind {
        record(name: typeName(type: node.extendedType), clause: node.inheritanceClause)
        return .visitChildren
    }

    func has(name: String, target: String, visited: Set<String> = []) -> Bool {
        if name == target { return true }
        if visited.contains(name) { return false }
        return (parents[name] ?? []).contains { has(name: $0, target: target, visited: visited.union([name])) }
    }
}

final class ViewSwitchExpressions: SyntaxVisitor {
    var expressions: [SwitchExprSyntax] = []

    init() { super.init(viewMode: .sourceAccurate) }

    override func visit(_ node: SwitchExprSyntax) -> SyntaxVisitorContinueKind {
        expressions.append(node)
        return .visitChildren
    }

    override func visit(_ node: StructDeclSyntax) -> SyntaxVisitorContinueKind { .skipChildren }
    override func visit(_ node: ClassDeclSyntax) -> SyntaxVisitorContinueKind { .skipChildren }
    override func visit(_ node: EnumDeclSyntax) -> SyntaxVisitorContinueKind { .skipChildren }
}

final class ArchitectureChecks: SyntaxVisitor {
    let path: String
    let locations: SourceLocationConverter
    let conformances: Conformances
    var count = 0

    init(path: String, tree: SourceFileSyntax, conformances: Conformances) {
        self.path = path
        self.locations = SourceLocationConverter(fileName: path, tree: tree)
        self.conformances = conformances
        super.init(viewMode: .sourceAccurate)
    }

    func report(node: some SyntaxProtocol, rule: String, message: String) {
        let location = locations.location(for: node.positionAfterSkippingLeadingTrivia)
        print("\(path):\(location.line):\(location.column): \(rule): \(message)")
        count += 1
    }

    func isAccessibilityMetadata(name: String) -> Bool {
        name.hasPrefix("accessibility") && name != "accessibility"
    }

    override func visit(_ node: MemberBlockItemListSyntax) -> SyntaxVisitorContinueKind {
        let fields = storedPropertyNames(members: node)
        if let first = fields.firstIndex(where: isAccessibilityMetadata),
           fields.dropFirst(first).contains(where: { !isAccessibilityMetadata(name: $0) }) {
            report(node: node, rule: "swift.accessibility-field-order", message: "Place accessibility fields after all other stored fields.")
        }
        return .visitChildren
    }

    func isApplicationSource() -> Bool {
        path.contains("/client/ios/DoglyadAI/") || path.hasPrefix("client/ios/DoglyadAI/")
    }

    func hasSinglePresentationState(name: String) -> Bool {
        guard name.hasSuffix("ViewModel"), !name.hasSuffix("RootViewModel"), conformances.has(name: name, target: "DModuleViewModel") else { return false }
        let stateProtocol = String(name.dropLast("ViewModel".count)) + "StateProtocol"
        return conformances.classModules.keys.filter {
            conformances.classModules[$0, default: []].contains(sourceModule(path: path)) && conformances.has(name: $0, target: stateProtocol)
        }.count == 1
    }

    func isDebugOnly(node: some SyntaxProtocol) -> Bool {
        var parent = node.parent
        while let current = parent {
            if let clause = current.as(IfConfigClauseSyntax.self), let condition = clause.condition?.trimmedDescription {
                let compact = condition.filter { !$0.isWhitespace }
                if compact == "DEBUG" || ((compact.hasPrefix("DEBUG&&") || compact.hasSuffix("&&DEBUG")) && !compact.contains("||")) {
                    return true
                }
            }
            parent = current.parent
        }
        return false
    }

    override func visit(_ node: ExtensionDeclSyntax) -> SyntaxVisitorContinueKind {
        let name = typeName(type: node.extendedType)
        let isStepBuilder = name == "InitializationProcess" && path.contains("/Core/Initialization/Steps/")
        if conformances.classModules[name, default: []].contains(sourceModule(path: path)), !isStepBuilder {
            report(node: node, rule: "swift.class-extension", message: "Keep this target's class implementation and conformances in the class declaration; only initialization step builders and adapters of other targets are exempt.")
        }
        return .visitChildren
    }

    func isPreviewType(name: String) -> Bool {
        (name.contains("Preview") && name.hasSuffix("View"))
            || name.hasSuffix("PreviewFactory") || name == "PreviewableModifier"
    }

    override func visit(_ node: StructDeclSyntax) -> SyntaxVisitorContinueKind {
        if isApplicationSource(), isPreviewType(name: node.name.text), !isDebugOnly(node: node) {
            report(node: node, rule: "swift.preview-debug", message: "Compile preview types and fixtures only under DEBUG.")
        }
        return .visitChildren
    }

    override func visit(_ node: ClassDeclSyntax) -> SyntaxVisitorContinueKind {
        if isApplicationSource(), isPreviewType(name: node.name.text), !isDebugOnly(node: node) {
            report(node: node, rule: "swift.preview-debug", message: "Compile preview types and fixtures only under DEBUG.")
        }
        return .visitChildren
    }

    override func visit(_ node: FunctionCallExprSyntax) -> SyntaxVisitorContinueKind {
        let labels = node.arguments.map { $0.label?.text ?? "" }
        if let first = labels.firstIndex(where: isAccessibilityMetadata),
           labels.dropFirst(first).contains(where: { !isAccessibilityMetadata(name: $0) }) || node.trailingClosure != nil {
            report(node: node, rule: "swift.accessibility-argument-order", message: "Pass accessibility arguments last; pass view-builder content as a labeled argument before them.")
        }
        if path.contains("/client/ios/DoglyadAI/") || path.hasPrefix("client/ios/DoglyadAI/"),
           node.calledExpression.as(MemberAccessExprSyntax.self)?.declName.baseName.text == "disabled" {
            report(node: node, rule: "swift.explicit-disabled", message: "Pass isDisabled to each interactive design-system component instead of disabling a view or container.")
        }
        return .visitChildren
    }

    func owner(node: some SyntaxProtocol) -> String? {
        var parent = node.parent
        while let current = parent {
            if let value = current.as(StructDeclSyntax.self) { return value.name.text }
            if let value = current.as(ClassDeclSyntax.self) { return value.name.text }
            if let value = current.as(EnumDeclSyntax.self) { return value.name.text }
            if let value = current.as(ActorDeclSyntax.self) { return value.name.text }
            if let value = current.as(ExtensionDeclSyntax.self) { return typeName(type: value.extendedType) }
            if current.is(ProtocolDeclSyntax.self) { return nil }
            parent = current.parent
        }
        return nil
    }

    func isView(name: String) -> Bool {
        ["View", "UIViewRepresentable", "UIViewControllerRepresentable"].contains {
            conformances.has(name: name, target: $0)
        }
    }

    func isAdapterEntry(node: FunctionDeclSyntax, owner: String) -> Bool {
        let labels = node.signature.parameterClause.parameters.map { $0.firstName.text }
        let method = node.name.text
        if (conformances.has(name: owner, target: "UIViewRepresentable")
            || conformances.has(name: owner, target: "UIViewControllerRepresentable"))
            && method == "makeCoordinator" && labels.isEmpty { return true }
        for (adapter, subject, label) in [
            ("UIViewRepresentable", "UIView", "uiView"),
            ("UIViewControllerRepresentable", "UIViewController", "uiViewController")
        ] where conformances.has(name: owner, target: adapter) {
            if method == "make\(subject)" && labels == ["context"] { return true }
            if method == "update\(subject)" && labels == ["_", "context"] { return true }
            if method == "dismantle\(subject)" && labels == ["_", "coordinator"] { return true }
            if method == "sizeThatFits" && labels == ["_", label, "context"] { return true }
        }
        return false
    }

    func isModifierAPI(node: FunctionDeclSyntax, owner: String) -> Bool {
        var parent = node.parent
        var isExtension = false
        while let current = parent {
            if current.is(ExtensionDeclSyntax.self) { isExtension = true; break }
            if current.is(StructDeclSyntax.self) || current.is(ClassDeclSyntax.self)
                || current.is(EnumDeclSyntax.self) || current.is(FunctionDeclSyntax.self) { break }
            parent = current.parent
        }
        guard isExtension, let result = node.signature.returnClause?.type, isView(name: typeName(type: result))
        else { return false }

        if owner == "View" { return true }

        guard let statements = node.body?.statements, statements.count == 1,
              let first = statements.first
        else { return false }
        let expression = first.item.as(ExprSyntax.self)
            ?? first.item.as(ReturnStmtSyntax.self)?.expression
        guard let call = expression?.as(FunctionCallExprSyntax.self) else { return false }
        if let reference = call.calledExpression.as(DeclReferenceExprSyntax.self) {
            return reference.baseName.text == "modifier"
        }
        if let member = call.calledExpression.as(MemberAccessExprSyntax.self) {
            return member.declName.baseName.text == "modifier" && member.base?.trimmedDescription == "self"
        }
        return false
    }

    func checkArgumentLabels(parameters: FunctionParameterListSyntax) {
        for parameter in parameters where parameter.firstName.text == "_" {
            report(node: parameter, rule: "swift.explicit-argument-label", message: "Declare an external argument label for every project-owned parameter.")
        }
    }

    func hasExternalArgumentLabels(node: FunctionDeclSyntax) -> Bool {
        guard let name = owner(node: node) else { return false }
        if isAdapterEntry(node: node, owner: name) { return true }
        let signature = node.name.text + "(" + node.signature.parameterClause.parameters.map { $0.firstName.text + ":" }.joined() + ")"
        let requirements: [(String, Set<String>)] = [
            ("PHPickerViewControllerDelegate", ["picker(_:didFinishPicking:)"]),
            ("WKNavigationDelegate", ["webView(_:decidePolicyFor:decisionHandler:)", "webView(_:didFinish:)", "webView(_:didFail:withError:)", "webView(_:didFailProvisionalNavigation:withError:)"]),
            ("AVCapturePhotoCaptureDelegate", ["photoOutput(_:didFinishProcessingPhoto:error:)", "photoOutput(_:didFinishCaptureFor:error:)"]),
            ("UIGestureRecognizerDelegate", ["gestureRecognizerShouldBegin(_:)"]),
            ("RequestInterceptor", ["adapt(_:for:completion:)"]),
            ("RequestAdapter", ["adapt(_:for:completion:)"]),
        ]
        if requirements.contains(where: { conformances.has(name: name, target: $0.0) && $0.1.contains(signature) }) { return true }
        guard node.modifiers.contains(where: { $0.name.text == "override" }) else { return false }
        if conformances.has(name: name, target: "UIViewController"), signature == "viewDidAppear(_:)" { return true }
        return signature == "visit(_:)" && ["SyntaxVisitor", "SyntaxRewriter"].contains { conformances.has(name: name, target: $0) }
    }

    override func visit(_ node: InitializerDeclSyntax) -> SyntaxVisitorContinueKind {
        checkArgumentLabels(parameters: node.signature.parameterClause.parameters)
        let labels = node.signature.parameterClause.parameters.map { $0.firstName.text }
        if let first = labels.firstIndex(where: isAccessibilityMetadata),
           labels.dropFirst(first).contains(where: { !isAccessibilityMetadata(name: $0) }) {
            report(node: node, rule: "swift.accessibility-parameter-order", message: "Place accessibility parameters last in the initializer.")
        }
        var parent = node.parent
        var fields: [String] = []
        while let value = parent {
            if let value = value.as(ClassDeclSyntax.self) {
                fields = storedPropertyNames(members: value.memberBlock.members); break
            }
            if let value = value.as(StructDeclSyntax.self) {
                fields = storedPropertyNames(members: value.memberBlock.members); break
            }
            if let value = value.as(ExtensionDeclSyntax.self) {
                fields = conformances.properties[typeName(type: value.extendedType)] ?? []; break
            }
            parent = value.parent
        }
        guard !fields.isEmpty, let body = node.body else { return .visitChildren }
        let parameters = node.signature.parameterClause.parameters.map { ($0.secondName ?? $0.firstName).text }
        var shadowed = Set(parameters)
        var assignments: [(String, String)] = []
        for statement in body.statements {
            if let declaration = statement.item.as(VariableDeclSyntax.self) {
                shadowed.formUnion(declaration.bindings.compactMap { $0.pattern.as(IdentifierPatternSyntax.self)?.identifier.text })
            }
            guard let expression = statement.item.as(SequenceExprSyntax.self) else { continue }
            let parts = Array(expression.elements)
            guard parts.count >= 3, parts[1].is(AssignmentExprSyntax.self) else { continue }
            let raw: String
            if let member = parts[0].as(MemberAccessExprSyntax.self), member.base?.trimmedDescription == "self" {
                raw = member.declName.baseName.text
            } else if let reference = parts[0].as(DeclReferenceExprSyntax.self), !shadowed.contains(reference.baseName.text) {
                raw = reference.baseName.text
            } else { continue }
            let field = fields.contains(raw) ? raw : raw.hasPrefix("_") ? String(raw.dropFirst()) : raw
            if fields.contains(field) { assignments.append((field, parts.dropFirst(2).map(\.description).joined().trimmingCharacters(in: .whitespacesAndNewlines))) }
        }
        let mapped = parameters.compactMap { parameter -> String? in
            if fields.contains(parameter) { return parameter }
            return assignments.first { $0.1 == parameter }?.0
        }
        if mapped != mapped.sorted(by: { fields.firstIndex(of: $0)! < fields.firstIndex(of: $1)! }) {
            report(node: node, rule: "swift.initializer-parameter-order", message: "Order initializer parameters by their stored property declarations.")
        }
        let assigned = assignments.map(\.0)
        if assigned != assigned.sorted(by: { fields.firstIndex(of: $0)! < fields.firstIndex(of: $1)! }) {
            report(node: node, rule: "swift.initializer-assignment-order", message: "Assign stored properties in declaration order; compute dependent values in local variables first.")
        }
        return .visitChildren
    }

    override func visit(_ node: ProtocolDeclSyntax) -> SyntaxVisitorContinueKind {
        if !node.name.text.hasSuffix("Protocol") {
            report(node: node, rule: "swift.protocol-name", message: "Project protocols must end with Protocol.")
        }
        return .visitChildren
    }

    override func visit(_ node: FunctionDeclSyntax) -> SyntaxVisitorContinueKind {
        let first = node.name.text.first
        if first?.isLetter == true || first == "_" {
            if !hasExternalArgumentLabels(node: node) { checkArgumentLabels(parameters: node.signature.parameterClause.parameters) }
        }
        if isApplicationSource(), ["previewable", "makePreviewable"].contains(node.name.text), !isDebugOnly(node: node) {
            report(node: node, rule: "swift.preview-debug", message: "Compile preview factories only under DEBUG; a conditional function body is insufficient.")
        }
        if let name = owner(node: node), isView(name: name),
           !isAdapterEntry(node: node, owner: name), !isModifierAPI(node: node, owner: name) {
            report(node: node, rule: "swift.view-method", message: "Move behavior to the view model or adapter; compose views in body.")
        }
        return .visitChildren
    }

    override func visit(_ node: VariableDeclSyntax) -> SyntaxVisitorContinueKind {
        let isPublished = node.attributes.contains {
            $0.as(AttributeSyntax.self).map { typeName(type: $0.attributeName) == "Published" } ?? false
        }
        for binding in node.bindings {
            let property = binding.pattern.as(IdentifierPatternSyntax.self)?.identifier.text
            if isPublished, let name = owner(node: node), hasSinglePresentationState(name: name), property != "focus",
               property?.hasSuffix("Controller") != true,
               binding.typeAnnotation.map({ typeName(type: $0.type).contains("Controller") }) != true {
                report(node: binding, rule: "swift.single-state-data", message: "Keep presentation data used by this module's only state in that immutable state; focus and owned controllers remain on the view model.")
            }
            if ["isDismissalRequested", "isClosing"].contains(property ?? ""), owner(node: node)?.hasSuffix("ViewModel") == true {
                report(node: binding, rule: "swift.dismissal-flag", message: "Use cancellation and operation/resource identity rather than a separate dismissal flag.")
            }
            if isApplicationSource(), property == "previewable", !isDebugOnly(node: node) {
                report(node: binding, rule: "swift.preview-debug", message: "Compile preview factories only under DEBUG.")
            }
        }
        guard let name = owner(node: node), isView(name: name) else { return .visitChildren }
        let hasBuilder = node.attributes.contains {
            $0.as(AttributeSyntax.self).map { typeName(type: $0.attributeName) == "ViewBuilder" } ?? false
        }
        for binding in node.bindings {
            if binding.pattern.as(IdentifierPatternSyntax.self)?.identifier.text == "body",
               let accessors = binding.accessorBlock {
                let switches = ViewSwitchExpressions()
                switches.walk(accessors)
                for expression in switches.expressions.dropFirst() {
                    report(node: expression, rule: "swift.view-state-switch", message: "Keep at most one switch in body; extract another presentation area into a named View.")
                }
            }
            guard binding.accessorBlock != nil,
                  binding.pattern.as(IdentifierPatternSyntax.self)?.identifier.text != "body"
            else { continue }

            if case let .accessors(accessors) = binding.accessorBlock?.accessors,
               accessors.allSatisfy({ ["didSet", "willSet"].contains($0.accessorSpecifier.text) }) {
                continue
            }
            let result = binding.typeAnnotation.map { typeName(type: $0.type) } ?? ""
            let knownView = ["AnyView", "Text", "Image", "Button", "Label", "Spacer", "Divider",
                             "HStack", "VStack", "ZStack", "Group", "ScrollView", "List", "ForEach",
                             "EmptyView", "Rectangle", "RoundedRectangle", "Circle"].contains(result)
            if hasBuilder || isView(name: result) || knownView {
                report(node: binding, rule: "swift.view-fragment", message: "Extract the computed view fragment into a named View type.")
            }
        }
        return .visitChildren
    }
}

do {
    let input = try JSONDecoder().decode(CheckInput.self, from: FileHandle.standardInput.readDataToEndOfFile())
    let paths = Set(input.context).union(input.files).sorted()
    let trees = try paths.map { ($0, Parser.parse(source: try String(contentsOfFile: $0, encoding: .utf8))) }
    let conformances = Conformances()
    for (path, tree) in trees {
        conformances.module = sourceModule(path: path)
        conformances.walk(tree)
    }
    let selected = Set(input.files)
    var failures = 0
    for (path, tree) in trees where selected.contains(path) {
        let checks = ArchitectureChecks(path: path, tree: tree, conformances: conformances)
        if tree.hasError {
            checks.report(node: tree, rule: "swift.syntax", message: "Fix Swift syntax before checking architecture.")
        } else {
            checks.walk(tree)
        }
        failures += checks.count
    }
    exit(failures == 0 ? 0 : 1)
} catch {
    FileHandle.standardError.write(Data("Architecture checker failed: \(error)\n".utf8))
    exit(2)
}
