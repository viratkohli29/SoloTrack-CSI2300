#!/bin/sh
cd "$(dirname "$0")" || exit 1
sh ./mvnw javafx:run
