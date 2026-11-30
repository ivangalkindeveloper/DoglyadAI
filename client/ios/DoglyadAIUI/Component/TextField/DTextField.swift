import SwiftUI

public struct DTextField<Focus: Hashable, Leading: View, Trailing: View>: DViewProtocol {
    @EnvironmentObject public var theme: DTheme
    @ObservedObject private var controller: DTextFieldController
    private let focus: DTextFieldFocus<Focus>?
    private let title: LocalizedStringResource
    private let placeholder: LocalizedStringResource
    private let mode: any DTextFieldModeProtocol
    private let keyboardType: UIKeyboardType
    private let autocapitalization: TextInputAutocapitalization?
    private let leading: Leading
    private let trailing: Trailing
    @FocusState private var isInternallyFocused: Bool
    @State private var inputText: String

    #if DEBUG
        @Environment(
            \.dPreviewFocusedField,
        ) private var previewFocusedField
        @State private var isPreviewKeyboardVisible = false
    #endif

    private let isDisabled: Bool
    private let accessibilityElement: AccessibilityChildBehavior?
    private let accessibilityIdentifier: String?

    public init(
        controller: DTextFieldController,
        focus: DTextFieldFocus<Focus>? = nil,
        title: LocalizedStringResource,
        placeholder: LocalizedStringResource,
        mode: any DTextFieldModeProtocol = DTextFieldSingleLineMode(),
        keyboardType: UIKeyboardType = .default,
        autocapitalization: TextInputAutocapitalization? = .sentences,
        @ViewBuilder leading: @escaping (() -> Leading) = {
            EmptyView()
        },
        @ViewBuilder trailing: @escaping (() -> Trailing) = {
            EmptyView()
        },
        isDisabled: Bool = false,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) {
        self.controller = controller
        self.focus = focus
        self.title = title
        self.placeholder = placeholder
        self.mode = mode
        self.keyboardType = keyboardType
        self.autocapitalization = autocapitalization

        self.leading = leading()
        self.trailing = trailing()
        _inputText = State(
            initialValue: controller.text,
        )
        self.isDisabled = isDisabled
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public init(
        controller: DTextFieldController,
        title: LocalizedStringResource,
        placeholder: LocalizedStringResource,
        mode: any DTextFieldModeProtocol = DTextFieldSingleLineMode(),
        keyboardType: UIKeyboardType = .default,
        autocapitalization: TextInputAutocapitalization? = .sentences,
        @ViewBuilder leading: @escaping (() -> Leading) = {
            EmptyView()
        },
        @ViewBuilder trailing: @escaping (() -> Trailing) = {
            EmptyView()
        },
        isDisabled: Bool = false,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) where Focus == Bool {
        self.init(
            controller: controller,
            focus: nil,
            title: title,
            placeholder: placeholder,
            mode: mode,
            keyboardType: keyboardType,
            autocapitalization: autocapitalization,
            leading: leading,
            trailing: trailing,
            isDisabled: isDisabled,
            accessibilityElement: accessibilityElement,
            accessibilityIdentifier: accessibilityIdentifier,
        )
    }

    private var isFocused: Bool {
        focus?.isFocused ?? isInternallyFocused
    }

    public var body: some View {
        Group {
            VStack(
                alignment: .leading,
                spacing: .zero,
            ) {
                ZStack {
                    RoundedRectangle(
                        cornerRadius: size.cardCornerRadius,
                    )
                    .fill(
                        fillColor,
                    )
                    .stroke(
                        borderColor,
                        lineWidth: 1,
                    )

                    HStack(
                        spacing: .zero,
                    ) {
                        if !(leading is EmptyView) {
                            leading.fixedSize()
                                .padding(
                                    .leading,
                                    size.s16,
                                )
                        }

                        VStack(
                            alignment: .leading,
                            spacing: .zero,
                        ) {
                            Text(
                                title,
                            )
                            .font(
                                .custom(
                                    family: .MontserratRegular,
                                    size: size.s10,
                                ),
                            )
                            .foregroundStyle(
                                titleColor,
                            )
                            .padding(
                                .bottom,
                                size.s2,
                            )

                            let field = TextField(
                                placeholder,
                                text: $inputText,
                                prompt: Text(
                                    verbatim: String(
                                        localized: placeholder,
                                    ),
                                )
                                .foregroundStyle(
                                    color.grayscalePlacehold,
                                ),
                                axis: mode.axis,
                            )
                            Group {
                                if let focus {
                                    field.focused(
                                        focus.state,
                                        equals: focus.value,
                                    )
                                } else {
                                    field.focused(
                                        $isInternallyFocused,
                                    )
                                }
                            }
                            .font(
                                typography.textSmall,
                            )
                            .foregroundStyle(
                                color.grayscaleHeader,
                            )
                            .multilineTextAlignment(
                                .leading,
                            )
                            .tint(
                                borderColor,
                            )
                            .lineLimit(
                                mode.lineLimit,
                            )
                            .keyboardType(
                                keyboardType,
                            )
                            .submitLabel(
                                mode.submitLabel,
                            )
                            .textInputAutocapitalization(
                                autocapitalization,
                            )
                        }

                        if !(trailing is EmptyView) {
                            trailing.fixedSize()
                                .padding(
                                    .leading,
                                    size.s16,
                                )
                        }
                    }
                    .padding(
                        size.s10,
                    )
                }

                if let error = controller.errorText, !error.isEmpty {
                    Text(
                        error,
                    )
                    .font(
                        typography.textXSmall,
                    )
                    .foregroundStyle(
                        color.dangerDefault,
                    )
                    .padding(
                        .top,
                        size.s4,
                    )
                    .padding(
                        .horizontal,
                        size.s8,
                    )
                    .transition(
                        .opacity,
                    )
                }
            }
            .fixedSize(
                horizontal: false,
                vertical: true,
            )
            .onTapGesture {
                guard !isDisabled, focus == nil, isFocused == false else {
                    return
                }
                isInternallyFocused = true
            }
            .onChange(
                of: inputText,
            ) { _, proposedText in
                controller.setText(
                    proposedValue: proposedText,
                )
                guard inputText != controller.text else {
                    return
                }
                inputText = controller.text
            }
            .onChange(
                of: controller.text,
            ) { _, text in
                guard inputText != text else {
                    return
                }
                inputText = text
            }
            .animation(
                theme.animation,
                value: isFocused,
            )
            .animation(
                theme.animation,
                value: controller.isError,
            )
            .animation(
                theme.animation,
                value: controller.errorText,
            )
        }
        .disabled(
            isDisabled,
        )
        .modifier(
            DAccessibilityModifier(
                element: accessibilityElement,
                identifier: accessibilityIdentifier,
            ),
        )
        #if DEBUG
        .task(
                id: previewFocusedField,
            ) {
                guard let focus, !isDisabled,
                      previewFocusedField == String(
                          reflecting: focus.value,
                      )
                else {
                    return
                }

                do {
                    try await Task.sleep(
                        for: .milliseconds(
                            200,
                        ),
                    )
                } catch {
                    return
                }
                focus.state.wrappedValue = focus.value
            }
            .onReceive(
                NotificationCenter.default.publisher(
                    for: UIResponder.keyboardDidShowNotification,
                ),
            ) { _ in
                isPreviewKeyboardVisible = true
            }
            .onReceive(
                NotificationCenter.default.publisher(
                    for: UIResponder.keyboardDidHideNotification,
                ),
            ) { _ in
                isPreviewKeyboardVisible = false
            }
            .overlay(
                alignment: .topLeading,
            ) {
                if let focus, previewFocusedField == String(
                    reflecting: focus.value,
                ),
                    isFocused, isPreviewKeyboardVisible
                {
                    Color.clear
                        .frame(
                            width: 1,
                            height: 1,
                        )
                        .accessibilityElement(
                            children: .ignore,
                        )
                        .accessibilityIdentifier(
                            "preview.focus.ready",
                        )
                        .allowsHitTesting(
                            false,
                        )
                }
            }
        #endif
    }
}

private extension DTextField {
    var fillColor: Color {
        if controller.isError || controller.errorText != nil {
            return color.dangerBackground
        }
        return color.grayscaleBackground
    }

    var titleColor: Color {
        if controller.isError || controller.errorText != nil {
            return color.dangerDefault
        }
        return isFocused ? color.primaryDefault : color.grayscalePlacehold
    }

    var borderColor: Color {
        if controller.isError || controller.errorText != nil {
            return color.dangerDefault
        }
        return isFocused ? color.primaryDefault : .clear
    }
}

#Preview {
    @Previewable let sampleText = "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum."
    @Previewable @State var inputTextController = DTextFieldController()

    VStack {
        Spacer()

        DTextField(
            controller: inputTextController,
            title: "Some title",
            placeholder: "Some placeholder for filling...",
            mode: DTextFieldMultiLineMode(),
        )

        Spacer()

        Button(
            "Show error",
        ) {
            inputTextController.showError(
                text: "Some Error",
            )
        }

        Button(
            "Set sample text",
        ) {
            inputTextController.setText(
                proposedValue: sampleText,
            )
        }
    }
    .padding()
    .background(
        .gray,
    )
    .dThemeWrapper()
}
