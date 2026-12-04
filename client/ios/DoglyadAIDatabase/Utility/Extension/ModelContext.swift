import SwiftData

extension ModelContext {
    static func prepareDeletion(
        of types: [any PersistentModel.Type],
        in container: ModelContainer,
    ) throws -> ModelContext {
        let context = ModelContext(
            container,
        )
        context.autosaveEnabled = false
        for type in types {
            try context.deleteRecords(
                of: type,
            )
        }
        return context
    }

    private func deleteRecords<T: PersistentModel>(
        of _: T.Type,
    ) throws {
        for record in try fetch(
            FetchDescriptor<T>(),
        ) {
            delete(
                record,
            )
        }
    }
}
