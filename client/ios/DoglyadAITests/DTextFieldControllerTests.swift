@testable import DoglyadAIUI
import Testing

struct DTextFieldControllerTests {
    init() {}

    @Test
    func returnsNilForEmptyText() {
        let inputTextController = DTextFieldController()

        #expect(
            inputTextController.value == nil,
        )
    }

    @Test
    func returnsCurrentNonEmptyText() {
        let inputTextController = DTextFieldController(
            initialText: "Value",
        )

        #expect(
            inputTextController.value == "Value",
        )
    }

    @Test
    func appliesFormattersToInitialAndUpdatedText() {
        let inputTextController = DTextFieldController(
            initialText: "12a",
            formatters: [DTextFieldIntegerFormatter()],
        )

        #expect(
            inputTextController.text == "12",
        )

        inputTextController.setText(
            proposedValue: "34b",
        )

        #expect(
            inputTextController.text == "34",
        )
    }

    @Test
    func revalidatesTextAfterFirstValidationAttempt() {
        let inputTextController = DTextFieldController(
            isRequired: true,
        )

        #expect(
            !inputTextController.validate(),
        )
        #expect(
            inputTextController.isError,
        )
        #expect(
            inputTextController.errorText == nil,
        )

        inputTextController.setText(
            proposedValue: "Value",
        )

        #expect(
            !inputTextController.isError,
        )
        #expect(
            inputTextController.errorText == nil,
        )

        inputTextController.setText(
            proposedValue: "",
        )

        #expect(
            inputTextController.isError,
        )
        #expect(
            inputTextController.errorText == nil,
        )
    }

    @Test
    func clearResetsTextAndValidationState() {
        let inputTextController = DTextFieldController(
            isRequired: true,
        )
        inputTextController.validate()

        inputTextController.clear()

        #expect(
            inputTextController.value == nil,
        )
        #expect(
            !inputTextController.isError,
        )
        #expect(
            inputTextController.errorText == nil,
        )
    }

    @Test
    func restoredTextIsRetainedAndValidatedBeforeEditing() {
        let inputTextController = DTextFieldController(
            formatters: [DTextFieldMaxLengthFormatter(
                maxLength: 3,
            )],
            validators: [DTextFieldLengthValidator(
                validRange: 0 ... 3,
                invalidValueErrorText: "Too long",
            )],
        )
        inputTextController.restoreText(
            storedValue: "Original text",
        )

        #expect(
            inputTextController.text == "Original text",
        )
        #expect(
            inputTextController.isError,
        )
        #expect(
            inputTextController.errorText == "Too long",
        )

        inputTextController.setText(
            proposedValue: "1234",
        )

        #expect(
            inputTextController.text == "123",
        )
        #expect(
            !inputTextController.isError,
        )
    }

    @Test
    func maxLengthFormatterFollowsOtherFormattersAndRetainsWholeCharacters() {
        let inputTextController = DTextFieldController(
            formatters: [
                DTextFieldRegexReplacingFormatter(
                    pattern: #"\s+"#,
                ),
                DTextFieldMaxLengthFormatter(
                    maxLength: 2,
                ),
            ],
        )
        inputTextController.setText(
            proposedValue: " 👨‍👩‍👧‍👦 е\u{301} x",
        )
        #expect(
            inputTextController.text == "👨‍👩‍👧‍👦е\u{301}",
        )
    }
}
