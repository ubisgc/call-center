# Team Leader Guide

## Agent Teams Architecture

This project uses Claude Code's experimental agent teams feature (`CLAUDE_CODE_EXPERIMENTAL_AGENT_TEAMS=1`).

Each agent has a dedicated skill file under `.claude/agent-skills/`. These files are **not** auto-injected — agents only load what they are explicitly told to read.

## Spawning agents

**Always** use `TeamCreate` first, then spawn every agent with the `team_name` parameter. Never use the generic `Agent` tool alone — it runs background tasks without tmux panes.

In each agent's spawn prompt, include:
> "Read your skill file at `.claude/agent-skills/{AgentName}/SKILL.md` before starting work. This is your only skill — do not load any other skill files."

## Team workflow
1. All project phases must be approved by the project owner (human) before proceeding.
2. The Team Leader assigns tasks to agents and coordinates their work.
3. When an agent completes its task list, it reports back to the Team Leader.
4. When all tasks are done, the Team Leader cleans up the team.
5. Agents run in tmux split panes (`teammateMode: "tmux"`) so each is visible.
6. If an agent is idle, run /clear and close it down.
