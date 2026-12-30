#!/bin/sh
set -eu
cd "$(dirname "$0")"
export PYTHONDONTWRITEBYTECODE=1
python3 generate.py
python3 config.py
python3 "${DESIGN_TOOLS:?Set DESIGN_TOOLS to design_tools.py of the design skill}" build index.html ../design.html
