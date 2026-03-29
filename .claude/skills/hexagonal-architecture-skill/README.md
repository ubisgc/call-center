# Hexagonal Architecture Skill for Claude Code

This folder is a ready-to-use Claude Code skill.

## Install

### Personal skill
Copy the folder to:

`~/.claude/skills/hexagonal-architect/`

So the main file becomes:

`~/.claude/skills/hexagonal-architect/SKILL.md`

### Project-local skill
Copy the folder to:

`.claude/skills/hexagonal-architect/`

## Invoke

Use it directly with:

`/hexagonal-architect`

Examples:
- `/hexagonal-architect design a Quarkus order service`
- `/hexagonal-architect review this package structure`
- `/hexagonal-architect refactor this Spring service to ports and adapters`

## Included files
- `SKILL.md` — main skill instructions
- `templates/hexagonal-service-template.md` — scaffolding checklist
- `templates/review-checklist.md` — architecture review checklist
- `examples/project-tree.txt` — sample folder/package layout
