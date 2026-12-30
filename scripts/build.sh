#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
python_bin=python3
if ! "$python_bin" -c 'import tomllib' 2>/dev/null; then
    python_bin=python
    "$python_bin" -c 'import tomllib' || { echo "Python 3.11+ required" >&2; exit 1; }
fi
mc=1.21.1
loader=all
args=()
for option in "$@"; do
    case "$option" in
        -PminecraftTarget=*) mc="${option#*=}" ;;
        both|all) loader=all ;;
        fabric|forge|neoforge) loader="$option" ;;
        *) args+=("$option") ;;
    esac
done
task=build
if [[ "$mc" == 1.21.1 && "$loader" != all ]]; then task=":$loader:build"; fi
"$python_bin" scripts/stage.py --minecraft "$mc" --loader "$loader"
bash ./gradlew "-PminecraftTarget=$mc" "$task" --console=plain "${args[@]}"
"$python_bin" scripts/stage.py --minecraft "$mc" --loader "$loader" --stage
