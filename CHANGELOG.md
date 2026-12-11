## 1.0.1

- fixed a crash when creating or loading a world. vanilla passes the tag map as read-only and the mod tried to add its tags straight into it, so you'd get `UnsupportedOperationException` in `MappedRegistry.bindTags`. it now merges into a copy instead
