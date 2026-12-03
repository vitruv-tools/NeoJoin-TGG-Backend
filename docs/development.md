# Development

This guide is for contributors to the TGG backend of NeoJoin.
The [readme](../readme.md) describes the usage; [Operators and Patterns](operators-and-patterns.md) explains the operators and their transformation to triple graph grammars (TGGs).

## Architecture

The backend turns the operators of a NeoJoin view into TGGs and generates eMoflon::Neo projects, which run on Neo4j and give bidirectional, incremental transformations between the source models and the view.
The readme section [Transformation of Operators to Triple Graph Grammars](../readme.md#transformation-of-operators-to-triple-graph-grammars) describes the pipeline from a user's perspective.

### Modules

All modules use the package root `tools.vitruv.neojoin.tgg` (`operators`, `transpiler`, `driver`, `emsl_utils`, `emsl_parser`).

| Module        | Content                                                                                                                                      |
| ------------- | -------------------------------------------------------------------------------------------------------------------------------------------- |
| `operators`   | Operator API with fluent builders, and `ViewExtractor` (AQR to `View`).                                                                      |
| `transpiler`  | Resolves the operators, builds the triple grammar, and writes it as eMSL.                                                                    |
| `driver`      | Generates the eMoflon::Neo Eclipse project (`API`, `Scaffolding`).                                                                           |
| `emsl-utils`  | Generation of eMSL (meta)models from EMF (meta)models, to create the input of a project. Used by the tests of `driver`, not by the pipeline. |
| `emsl-parser` | Parser for eMSL (meta)models, used to validate generated grammars in tests.                                                                  |
| `p2wrappers`  | Maven wrapper for the eMoflon::Neo eMSL bundle (`org.emoflon.neo.emsl`), not published.                                                      |

Details of the rows:

* `operators`: The operator API (`View`, `Query`, `Selection`, `Projection`, `Filter`, `Link`, `Containment`, ...) is built with fluent builders (`Query.from(..).create(..).build()`). `Projection`, `Filter` and `PatternLink` are sealed; the variants of `Projection` and `Filter` are nested records (`Projection.SimpleProjection`, `Filter.ConstantFilter`, ...). `ViewExtractor` converts the AQR to a `View`. The module depends on `model` and `expression-parser` of the NeoJoin repository.
* `transpiler`: `TranspilerQueryResolver` resolves the operators into `Resolved*` operators. The graph model (`graph/pattern`, `graph/tgg`) holds the `TripleRule`s and the `TripleGrammar`. `EmoflonTripleGraphGrammarPreprocessor` adapts the grammar to eMoflon::Neo, and `TripleGraphPrinter` writes it as eMSL with jte templates. The `Resolved*` counterparts of the operators are in packages below `operators` (for example `operators/projections` and `operators/filters` for the nested records of `Projection` and `Filter`, and `operators/reference_operators`); not every operator has one.
* `driver`: `API` and `Scaffolding` generate the eMoflon::Neo Eclipse project (jte templates and constraint solvers in `src/main/resources`). The tests of `driver` also use `common` and `frontend/language` of the NeoJoin repository (test scope).
* `p2wrappers`: The eMoflon::Neo eMSL bundle (`org.emoflon.neo.emsl`) is only available on a p2 update site and needs the plugin repository `artifactory.openntf.org`. The wrapper is not published to Maven Central; the backend publishes no artifacts and no other repository depends on it.

### Pipeline internals

Text output (eMSL and the project files) is generated with [jte](https://jte.gg/) templates.
The templates and the constraint solver sources are loaded as resources by paths that are strings in the code: `tools/vitruv/neojoin/tgg/transpiler/templates` (`TripleGraphPrinter`), `tools/vitruv/neojoin/tgg/driver/templates` (`Scaffolding`) and `tools/vitruv/neojoin/tgg/driver/constraints/%s.java` (`ConstraintSolver`). `emsl-utils` precompiles its templates at build time from `src/main/resources/tools/vitruv/neojoin/tgg/emsl_utils/templates` (`sourceDirectory` of the jte plugin in its `pom.xml`).
The compiler does not check these paths; `GenerateTripleGraphGrammarProjectTest` in `driver` covers the templates and the paths.
When you move a package, update these strings.

## Build

Requirements: JDK 21 or later.

```sh
./mvnw verify                                   # build and test all modules
./mvnw test -pl transpiler -am -Dtest=PatternTest -Dsurefire.failIfNoSpecifiedTests=false   # one test class (transpiler depends on operators)
```

* The first build needs network access: `p2wrappers/emsl` resolves the eMoflon::Neo eMSL bundle from a p2 update site (`https://emoflon.org/emoflon-neo-updatesite/snapshot`) with the plugin repository `artifactory.openntf.org` (`p2-layout-resolver`).
* The build resolves the NeoJoin artifacts (`model`, `expression-parser`, and in the tests of `driver` also `common` and `frontend/language`) from the Maven Central snapshot repository, which the NeoJoin repository updates with every nightly build. CI passes `--update-snapshots` to get the latest snapshots.
* When you run one module alone (`-pl <module>`), add `-am` (as above) so that Maven builds the modules it depends on from the working tree; otherwise it looks for their snapshot jars in the local and the remote repository.
* The enforcer rule `requireUpperBoundDeps` (root `pom.xml`) fails the build when a dependency is resolved to a lower version than one that another dependency asks for (Maven picks the nearest version, not the highest). Manage the version in the root `pom.xml`, unless the library is one of those shared with NeoJoin (see "Dependencies"): raise those in the BOM of NeoJoin.
* This repository does not publish artifacts; the CI workflow only builds and tests it.

## Conventions

* **Formatting** (`.editorconfig`): 4-space indent (2 for YAML and `pom.xml`), UTF-8, final newline, no trailing whitespace. Multi-line argument lists and record components go one per line with the closing parenthesis on its own line.
* **Checkstyle**: `checkstyle.xml` (the same file as in the other NeoJoin repositories: 4-space indent, line length 120, no wildcard imports; Javadoc is not required, only the format of existing Javadoc is checked). The check is optional for local builds (see the readme, "Code Style"); the CI job `Checkstyle` checks all modules and fails on violations.
* **Modern Java**: prefer `record`s for data, `sealed interface` with records for sum types, `var` for locals, text blocks, streams, switch expressions and `instanceof` pattern matching. This repository requires Java 21.
* **Javadoc** on public classes and non-trivial methods. Inline comments are short lowercase phrases.
* **Errors**: queries with unsupported features are rejected with `UnsupportedProjectionException` (module `operators`) or `UnsupportedOperationException`; the readme lists them under "Limitations". Reference expressions that cannot be parsed throw `UnsupportedReferenceExpressionException` from the `expression-parser`. Checked exceptions and I/O problems are mostly wrapped in `RuntimeException`.
* **Commits**: a short imperative subject. Dependabot uses the prefixes `Maven(deps):` and `GitHub Actions(deps):`.

## Testing

* Every behavior change needs tests in the affected module. Tests are platform-independent: use `Path` and `URI` APIs and `@TempDir`, and never hard-code separators or line endings.
* Test classes end in `Test`, are usually package-private, use JUnit Jupiter and AssertJ, and have method names that describe the behavior. Prefer AssertJ assertions over `assertEquals`.
* `transpiler`: build a `View` with the operator API and assert on the `toString()` of operators and generated rules; update the expected strings deliberately when the rule output changes. Tests of the graph model extend `AbstractTripleGraphGrammarTest` (`graph/tgg`). Some reference operators have a `Resolved*Test` (for example `ResolvedMapTest`).
* `driver`: `GenerateTripleGraphGrammarProjectTest` generates a project from a NeoJoin query (with the NeoJoin language frontend), parses the generated grammar with the eMSL parser, and checks that unsupported queries are rejected.
* `emsl-utils`: `EmslMetamodelGeneratorTest` and `EmslModelGeneratorTest`.

## Dependencies

Dependabot proposes Maven and GitHub Actions updates daily (`.github/dependabot.yml`).
Dependabot does not propose ignored updates again, so whoever changes the update trigger revisits the rule.

The root `pom.xml` imports the BOM of NeoJoin (`tools.vitruv.neojoin.bom` in `neojoin.version`) for the libraries that this repository shares with NeoJoin, for example Xtext, EMF, Guava and JUnit; the full list is in `bom/pom.xml` of NeoJoin.
Modules declare them without a version, and Dependabot proposes their updates only in the NeoJoin repository.
A new version reaches this build with the next nightly snapshot of NeoJoin, without a pull request here; a build that needs a higher version of one of them (`requireUpperBoundDeps`) needs a change of the BOM in NeoJoin first.

| Dependency                                        | Rule                                    | Reason                                                                                                                                                                                                                                                    | Update trigger                                                                                                                             |
| ------------------------------------------------- | --------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------ |
| Libraries shared with NeoJoin (see above)         | imported from the NeoJoin BOM           | NeoJoin brings them along (`model`, `expression-parser`; `frontend/language` in the tests of `driver`); one version is tested in NeoJoin first.                                                                                                           | NeoJoin changes its BOM.                                                                                                                   |
| `org.eclipse.platform:org.eclipse.core.resources` | managed in the root `pom.xml`           | The NeoJoin BOM manages `equinox.common` and `org.eclipse.osgi` in the versions that it asks for; the platform jars have to match: an older `equinox.common` next to a newer `core.resources` fails the tests of `emsl-utils` with a `SecurityException`. | An update of `core.resources`: raise `equinox.common` and `org.eclipse.osgi` in the NeoJoin BOM first, as `requireUpperBoundDeps` reports. |
| NeoJoin artifacts and BOM                         | `neojoin.version` in the root `pom.xml` | The build uses the snapshot versions of the NeoJoin repository; see "Build".                                                                                                                                                                              | None; `--update-snapshots` fetches the latest snapshot.                                                                                    |

Details of the rows:

* Shared libraries: the eMSL bundle of `p2wrappers/emsl` also needs the ANTLR runtime 3.2 that the BOM manages (Xtext requires `[3.2.0,3.2.1)`; ANTLR 3.5 breaks the generated parsers). When NeoJoin changes the ANTLR runtime, check the tests of `emsl-parser` and `driver`.

Rules for the POMs:

* **Versions** of libraries and plugins are only in the root `pom.xml` (and in the NeoJoin BOM); the modules declare none, except `${project.version}` for the modules of this repository.
* **Order of declarations:** the `<dependencies>` of a module are in groups, separated by an empty line: modules of this repository, other libraries (including the NeoJoin artifacts), then the same two groups with `test` scope. A declaration whose presence or scope is not obvious has a comment (for example the run-time dependencies of the eMSL bundle in `emsl-parser`). In the `<dependencyManagement>` of the root `pom.xml`, the import of the BOM is the first entry: of several imported BOMs that manage the same library, the first one wins (an entry of the POM itself wins regardless of its position).
* **Declaring dependencies:** every module declares the libraries whose classes its code uses, also when another dependency brings them. When only the tests use a library but the main code needs it at run time through another dependency, the declaration keeps the compile scope and has a comment: a direct declaration with `test` scope demotes the transitive compile dependency in that module and removes it from the run-time class path.

## Issues and Pull Requests

* Issue types are Bug, Feature and Task. Labels: `area: build`, `area: docs` or `area: tests` where they fit, `refactoring`, `breaking change`, `dependencies` (set by Dependabot), `status: blocked` or `status: needs discussion` for open items, and `good first issue`. The scheme is the one of the NeoJoin repository without its component areas; work in the repository's own single area needs no area label. Do not use labels for what the issue type or the close reason says (bug, feature, duplicate, not planned).
* The release notes (`.github/release.yml`) list pull requests labeled `breaking change` and `dependencies` separately; they are based on labels because GitHub does not read issue types there.
* Pull requests follow `.github/PULL_REQUEST_TEMPLATE.md`. They are squash-merged, so the pull request title becomes the commit subject (`(#NNN)` is appended).
* The history before the standalone repository contains the commits of the NeoJoin repository; `(#NNN)` in older commit messages refers to issues and pull requests of [vitruv-tools/NeoJoin](https://github.com/vitruv-tools/NeoJoin).
