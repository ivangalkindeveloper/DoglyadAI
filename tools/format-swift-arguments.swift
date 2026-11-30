import Foundation
import SwiftParser
import SwiftSyntax

enum TypeMemberGroup: Int, CaseIterable {
    case field
    case initializer
    case accessor
    case method

    init(declaration: DeclSyntax) {
        if let property = declaration.as(VariableDeclSyntax.self) {
            let isComputed = property.bindings.contains { binding in
                guard let block = binding.accessorBlock else { return false }
                switch block.accessors {
                case .getter:
                    return true
                case let .accessors(accessors):
                    return accessors.contains {
                        $0.accessorSpecifier.tokenKind != .keyword(.willSet)
                            && $0.accessorSpecifier.tokenKind != .keyword(.didSet)
                    }
                @unknown default:
                    return true
                }
            }
            self = isComputed ? .accessor : .field
        } else if declaration.is(InitializerDeclSyntax.self) {
            self = .initializer
        } else if declaration.is(SubscriptDeclSyntax.self) {
            self = .accessor
        } else {
            self = .method
        }
    }
}


final class TypeMemberOrder: SyntaxRewriter {
    override func visit(_ node: StringLiteralExprSyntax) -> ExprSyntax {
        ExprSyntax(node)
    }

    override func visit(_ node: ClassDeclSyntax) -> DeclSyntax {
        var result = super.visit(node).cast(ClassDeclSyntax.self)
        result.memberBlock.members = ordered(members: result.memberBlock.members)
        return DeclSyntax(result)
    }

    override func visit(_ node: StructDeclSyntax) -> DeclSyntax {
        var result = super.visit(node).cast(StructDeclSyntax.self)
        result.memberBlock.members = ordered(members: result.memberBlock.members)
        return DeclSyntax(result)
    }

    override func visit(_ node: ExtensionDeclSyntax) -> DeclSyntax {
        var result = super.visit(node).cast(ExtensionDeclSyntax.self)
        result.memberBlock.members = ordered(members: result.memberBlock.members)
        return DeclSyntax(result)
    }

    private func ordered(members: MemberBlockItemListSyntax) -> MemberBlockItemListSyntax {

        guard !members.contains(where: { $0.decl.is(IfConfigDeclSyntax.self) }) else {
            return members
        }
        return MemberBlockItemListSyntax(
            TypeMemberGroup.allCases.flatMap { group in
                members.filter { TypeMemberGroup(declaration: $0.decl) == group }
            }
        )
    }
}



final class ArgumentLineBreaks: SyntaxRewriter {
    override func visit(_ node: MemberBlockItemListSyntax) -> MemberBlockItemListSyntax {
        let members = super.visit(node)
        return MemberBlockItemListSyntax(members.enumerated().map { index, member in
            var result = member
            if index > 0 {
                let previous = members[members.index(members.startIndex, offsetBy: index - 1)]
                let isGroupBoundary = TypeMemberGroup(declaration: previous.decl) != TypeMemberGroup(declaration: result.decl)
                if isGroupBoundary || isCallable(declaration: previous.decl) || isCallable(declaration: result.decl) {
                    result.leadingTrivia = startingAfterBlankLine(trivia: result.leadingTrivia)
                } else if TypeMemberGroup(declaration: previous.decl) == .field,
                          TypeMemberGroup(declaration: result.decl) == .field {
                    result.leadingTrivia = Trivia(pieces: result.leadingTrivia.map { piece in
                        switch piece {
                        case .newlines: .newlines(1)
                        case .carriageReturns: .carriageReturns(1)
                        case .carriageReturnLineFeeds: .carriageReturnLineFeeds(1)
                        default: piece
                        }
                    })
                }
            }
            return result
        })
    }

    private func isCallable(declaration: DeclSyntax) -> Bool {
        declaration.is(FunctionDeclSyntax.self)
            || declaration.is(InitializerDeclSyntax.self)
            || declaration.is(DeinitializerDeclSyntax.self)
    }

    override func visit(_ node: CodeBlockItemListSyntax) -> CodeBlockItemListSyntax {
        let statements = super.visit(node)
        guard isViewBuilderScope(node: node) else {
            return CodeBlockItemListSyntax(statements.enumerated().map { index, statement in
                var result = statement
                if index > 0 {
                    let previous = statements[statements.index(statements.startIndex, offsetBy: index - 1)]
                    if isScopeDeclaration(item: previous) || isScopeDeclaration(item: statement) {
                        result.leadingTrivia = startingAfterBlankLine(trivia: result.leadingTrivia)
                    }
                }
                return result
            })
        }
        return CodeBlockItemListSyntax(statements.enumerated().map { index, statement in
            var result = statement
            if index > 0, isPresentation(statement: statement) {
                result.leadingTrivia = startingAfterBlankLine(trivia: result.leadingTrivia)
            }
            return result
        })
    }

    private func isScopeDeclaration(item: CodeBlockItemSyntax) -> Bool {
        item.item.is(ClassDeclSyntax.self) || item.item.is(StructDeclSyntax.self)
            || item.item.is(EnumDeclSyntax.self) || item.item.is(ExtensionDeclSyntax.self)
            || item.item.is(ProtocolDeclSyntax.self) || item.item.is(FunctionDeclSyntax.self)
    }

    override func visit(_ node: CodeBlockSyntax) -> CodeBlockSyntax {
        var result = super.visit(node)
        if !result.statements.isEmpty {
            result.statements = multilineStatements(statements: result.statements)
            result.rightBrace.leadingTrivia = startingOnNewLine(trivia: result.rightBrace.leadingTrivia)
        }
        return result
    }

    override func visit(_ node: ClosureExprSyntax) -> ExprSyntax {
        var result = super.visit(node).cast(ClosureExprSyntax.self)
        if !result.statements.isEmpty {
            result.statements = multilineStatements(statements: result.statements)
            result.rightBrace.leadingTrivia = startingOnNewLine(trivia: result.rightBrace.leadingTrivia)
        }
        return ExprSyntax(result)
    }

    override func visit(_ node: AccessorBlockSyntax) -> AccessorBlockSyntax {
        var result = super.visit(node)
        switch result.accessors {
        case let .getter(statements) where !statements.isEmpty:
            result.accessors = .getter(multilineStatements(statements: statements))
            result.rightBrace.leadingTrivia = startingOnNewLine(trivia: result.rightBrace.leadingTrivia)
        case let .accessors(accessors) where !accessors.isEmpty:
            result.accessors = .accessors(AccessorDeclListSyntax(accessors.map { accessor in
                var accessor = accessor
                accessor.leadingTrivia = startingOnNewLine(trivia: accessor.leadingTrivia)
                return accessor
            }))
            result.rightBrace.leadingTrivia = startingOnNewLine(trivia: result.rightBrace.leadingTrivia)
        default: break
        }
        return result
    }

    override func visit(_ node: SwitchExprSyntax) -> ExprSyntax {
        var result = super.visit(node).cast(SwitchExprSyntax.self)
        if !result.cases.isEmpty {
            result.cases = SwitchCaseListSyntax(result.cases.map { element in
                var element = element
                element.leadingTrivia = startingOnNewLine(trivia: element.leadingTrivia)
                return element
            })
            result.rightBrace.leadingTrivia = startingOnNewLine(trivia: result.rightBrace.leadingTrivia)
        }
        return ExprSyntax(result)
    }

    override func visit(_ node: SwitchCaseSyntax) -> SwitchCaseSyntax {
        var result = super.visit(node)
        if result.statements.description.contains("\n") {
            result.statements = multilineStatements(statements: result.statements)
        }
        return result
    }

    private func multilineStatements(statements: CodeBlockItemListSyntax) -> CodeBlockItemListSyntax {
        CodeBlockItemListSyntax(statements.map { statement in
            var result = statement
            result.leadingTrivia = startingOnNewLine(trivia: result.leadingTrivia)
            return result
        })
    }

    private func isPresentation(statement: CodeBlockItemSyntax) -> Bool {
        statement.item.is(ExprSyntax.self) || statement.item.is(IfConfigDeclSyntax.self)
    }

    private func isViewBuilderScope(node: some SyntaxProtocol) -> Bool {
        var parent = node.parent
        while let current = parent {
            if let argument = current.as(LabeledExprSyntax.self),
               let label = argument.label?.text,
               label == "action" || label == "get" || label == "set" || label.hasPrefix("on") {
                return false
            }
            if let trailing = current.as(MultipleTrailingClosureElementSyntax.self),
               trailing.label.text.hasPrefix("on") { return false }
            if let call = current.as(FunctionCallExprSyntax.self) {
                let name = call.calledExpression.as(DeclReferenceExprSyntax.self)?.baseName.text
                    ?? call.calledExpression.as(MemberAccessExprSyntax.self)?.declName.baseName.text ?? ""
                if name == "Task" || name == "task" || name.hasPrefix("on") { return false }
            }
            if let macro = current.as(MacroExpansionExprSyntax.self), macro.macroName.text == "Preview" {
                return true
            }
            if let binding = current.as(PatternBindingSyntax.self), binding.accessorBlock != nil {
                if binding.typeAnnotation?.type.as(SomeOrAnyTypeSyntax.self)?.constraint.trimmedDescription == "View" {
                    return true
                }
                guard binding.pattern.as(IdentifierPatternSyntax.self)?.identifier.text == "body" else { return false }
                return hasViewOwner(node: binding)
            }
            if let function = current.as(FunctionDeclSyntax.self) {
                let hasBuilder = function.attributes.contains {
                    $0.as(AttributeSyntax.self)?.attributeName.trimmedDescription == "ViewBuilder"
                }
                return hasBuilder || function.name.text == "body"
                    && function.signature.returnClause?.type.trimmedDescription.contains("View") == true
            }
            parent = current.parent
        }
        return false
    }

    private func hasViewOwner(node: some SyntaxProtocol) -> Bool {
        var parent = node.parent
        while let current = parent {
            let inheritance: InheritanceClauseSyntax?
            if let value = current.as(StructDeclSyntax.self) { inheritance = value.inheritanceClause }
            else if let value = current.as(ClassDeclSyntax.self) { inheritance = value.inheritanceClause }
            else if let value = current.as(EnumDeclSyntax.self) { inheritance = value.inheritanceClause }
            else { parent = current.parent; continue }
            return inheritance?.inheritedTypes.contains {
                let name = $0.type.trimmedDescription.split(separator: ".").last.map(String.init) ?? ""
                return name == "View" || name.hasSuffix("ViewProtocol") || name == "ViewModifier"
            } == true
        }
        return false
    }

    override func visit(_ node: StringLiteralExprSyntax) -> ExprSyntax {


        ExprSyntax(node)
    }

    override func visit(_ node: FunctionCallExprSyntax) -> ExprSyntax {
        var result = super.visit(node).cast(FunctionCallExprSyntax.self)
        if !result.arguments.isEmpty, var rightParen = result.rightParen {
            result.arguments = wrapped(list: result.arguments)
            rightParen.leadingTrivia = startingOnNewLine(trivia: rightParen.leadingTrivia)
            result.rightParen = rightParen
        }
        return ExprSyntax(result)
    }

    override func visit(_ node: SubscriptCallExprSyntax) -> ExprSyntax {
        var result = super.visit(node).cast(SubscriptCallExprSyntax.self)
        if !result.arguments.isEmpty {
            result.arguments = wrapped(list: result.arguments)
            result.rightSquare.leadingTrivia = startingOnNewLine(trivia: result.rightSquare.leadingTrivia)
        }
        return ExprSyntax(result)
    }

    override func visit(_ node: MacroExpansionExprSyntax) -> ExprSyntax {
        var result = super.visit(node).cast(MacroExpansionExprSyntax.self)
        if !result.arguments.isEmpty, var rightParen = result.rightParen {
            result.arguments = wrapped(list: result.arguments)
            rightParen.leadingTrivia = startingOnNewLine(trivia: rightParen.leadingTrivia)
            result.rightParen = rightParen
        }
        return ExprSyntax(result)
    }

    override func visit(_ node: FunctionParameterClauseSyntax) -> FunctionParameterClauseSyntax {
        var result = super.visit(node)
        if !result.parameters.isEmpty {
            result.parameters = wrapped(list: result.parameters)
            result.rightParen.leadingTrivia = startingOnNewLine(trivia: result.rightParen.leadingTrivia)
        }
        return result
    }

    override func visit(_ node: AttributeSyntax) -> AttributeSyntax {
        var result = super.visit(node)
        if let arguments = result.arguments?.as(LabeledExprListSyntax.self),
           !arguments.isEmpty, var rightParen = result.rightParen {
            result.arguments = .argumentList(wrapped(list: arguments))
            rightParen.leadingTrivia = startingOnNewLine(trivia: rightParen.leadingTrivia)
            result.rightParen = rightParen
        }
        return result
    }

    private func wrapped<List: SyntaxCollection>(list: List) -> List
        where List.Element: WithTrailingCommaSyntax {
        List(list.map { element in
            var result = element
            result.leadingTrivia = startingOnNewLine(trivia: result.leadingTrivia)
            if result.trailingComma == nil {

                let trailing = result.trailingTrivia
                result.trailingTrivia = []
                result.trailingComma = .commaToken(trailingTrivia: trailing)
            }
            return result
        })
    }

    private func startingOnNewLine(trivia: Trivia) -> Trivia {

        if trivia.contains(where: { piece in
            switch piece {
            case .newlines, .carriageReturns, .carriageReturnLineFeeds:
                return true
            default:
                return false
            }
        }) {
            return trivia
        }
        return .newline + trivia
    }

    private func startingAfterBlankLine(trivia: Trivia) -> Trivia {
        var lineBreaks = 0
        for piece in trivia {
            switch piece {
            case let .newlines(count), let .carriageReturns(count), let .carriageReturnLineFeeds(count):
                lineBreaks += count
            case .spaces, .tabs:
                continue
            default:
                return lineBreaks >= 2 ? trivia : .newlines(2 - lineBreaks) + trivia
            }
        }
        return lineBreaks >= 2 ? trivia : .newlines(2 - lineBreaks) + trivia
    }
}

enum FormatError: Error, CustomStringConvertible {
    case invalidSyntax(String)
    case changedTokens(String)

    var description: String {
        switch self {
        case let .invalidSyntax(path):
            return "Cannot format invalid Swift syntax: \(path)"
        case let .changedTokens(path):
            return "Formatting changed tokens or comments: \(path)"
        }
    }
}

func significantContent(tree: SourceFileSyntax) -> [String] {
    tree.tokens(viewMode: .sourceAccurate).flatMap { token in
        let comments = (token.leadingTrivia + token.trailingTrivia).compactMap { piece -> String? in
            switch piece {
            case let .lineComment(text), let .blockComment(text),
                 let .docLineComment(text), let .docBlockComment(text):
                return text
            default:
                return nil
            }
        }
        return (token.tokenKind == .comma ? [] : [token.text]) + comments
    }
}

func formatted(source: String, path: String) throws -> String {
    let before = Parser.parse(source: source)
    guard !before.hasError else { throw FormatError.invalidSyntax(path) }
    let ordered = TypeMemberOrder().rewrite(before)
    guard significantContent(tree: before).sorted() == significantContent(tree: ordered.cast(SourceFileSyntax.self)).sorted() else {
        throw FormatError.changedTokens(path)
    }
    let rewritten = ArgumentLineBreaks().rewrite(ordered).description
    let after = Parser.parse(source: rewritten)
    guard !after.hasError else { throw FormatError.invalidSyntax(path) }
    guard significantContent(tree: ordered.cast(SourceFileSyntax.self)) == significantContent(tree: after) else {
        throw FormatError.changedTokens(path)
    }
    return rewritten
}

do {
    if CommandLine.arguments.contains("--stdin") {
        let input = String(decoding: FileHandle.standardInput.readDataToEndOfFile(), as: UTF8.self)
        print(try formatted(source: input, path: "stdin"), terminator: "")
    } else {
        let paths = try JSONDecoder().decode([String].self, from: FileHandle.standardInput.readDataToEndOfFile())
        let check = CommandLine.arguments.contains("--check")

        let changes = try paths.compactMap { path -> (String, String)? in
            let source = try String(contentsOfFile: path, encoding: .utf8)
            let result = try formatted(source: source, path: path)
            return result == source ? nil : (path, result)
        }
        for (path, result) in changes {
            if check {
                print("Swift layout changes required: \(path)")
            } else {
                try result.write(toFile: path, atomically: true, encoding: .utf8)
            }
        }
        print("Swift layout: \(changes.count) files \(check ? "need changes" : "formatted").")
        if check, !changes.isEmpty { exit(1) }
    }
} catch {
    FileHandle.standardError.write(Data("\(error)\n".utf8))
    exit(1)
}
