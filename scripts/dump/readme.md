# Dump Target eMSL model from Neo4j
This project allows dumping NeoCore models stored in a Neo4j database as textual eMSL models.
eMSL is a textual transformation and (meta)modelling language.
NeoCore describes meta-models as Neo4j graphs.
It follows the structure of [ECore](https://eclipse.dev/modeling/emf/).
NeoCore and eMSL are used by the graph transformation engine [eMoflon::Neo](https://github.com/eMoflon/emoflon-neo).

## Prerequisites

* [Node.js](https://nodejs.org/) with npm
* A running Neo4j database that contains the NeoCore models, for example the one of a generated eMoflon::Neo project after a run of its runners
* The connection settings in `config/default.json`: `connectionUri` (default `bolt://localhost:7687`), `username` and `password`. Adapt them to your database.

Install the dependencies once:

```sh
cd scripts/dump
npm clean-install
```

## Usage

The script reads `config/default.json` relative to the current directory, so run it from `scripts/dump`.
To dump the "Source" and "Target" model in the database to the standard output run:

```sh
node dump
```

It queries the NeoCore meta-model to automatically identify attributes that are not specified by the meta-model.
Those attributes use a `~` instead of a `.` before the attribute name in the eMSL model.
It also checks the data type in the meta-model: values of `EString` attributes are quoted, other values (for example enum literals, numbers and booleans) are written unquoted.

To dump synced models in the database, update the names in the call to `extractModels`.
