#!/usr/bin/env bash
set -euo pipefail

ENV_FILE="stack_my_settings"
COMPOSE_FILE="docker-compose.yml"
DEV_COMPOSE_FILE="docker-compose.dev.yml"
BACKEND_DIR="backend/localadvisor"

open_terminal() {
  local title="$1"
  local cmd="printf '\033]0;%s\007' '$title' && $2; exec bash"
  if command -v ptyxis &> /dev/null; then
    ptyxis --tab -- bash -c "$cmd" &>/dev/null &
  elif command -v gnome-terminal &> /dev/null; then
    gnome-terminal -- bash -c "$cmd" &>/dev/null &
  elif command -v xdg-terminal-exec &> /dev/null; then
    xdg-terminal-exec bash -c "$cmd" &>/dev/null &
  elif command -v xterm &> /dev/null; then
    xterm -T "$title" -hold -e "$cmd" &>/dev/null &
  elif command -v konsole &> /dev/null; then
    konsole --hold -e bash -c "$cmd" &>/dev/null &
  elif command -v x-terminal-emulator &> /dev/null; then
    x-terminal-emulator -e bash -c "$cmd" &>/dev/null &
  else
    echo "Running in current terminal (no separate terminal emulator found): $cmd"
    eval "$cmd" &
  fi
}

open_jshell() {
  open_terminal "LocalAdvisor DB Shell (JShell)" "$(pwd)/$BACKEND_DIR/jshell.sh"
}

compose_files() {
  local files=(-f "$COMPOSE_FILE")
  if [[ "${DEV_MODE:-0}" == "1" ]]; then
    files+=(-f "$DEV_COMPOSE_FILE")
  fi
  printf '%s\n' "${files[@]}"
}

compose_cmd() {
  local files=()
  while IFS= read -r line; do files+=("$line"); done < <(compose_files)
  printf 'docker compose --env-file %q' "$ENV_FILE"
  printf ' %q' "${files[@]}"
}

open_logs() {
  local files=()
  while IFS= read -r line; do files+=("$line"); done < <(compose_files)
  local cmd="cd $(pwd) && docker compose --env-file $ENV_FILE ${files[*]} logs -f"
  open_terminal "LocalAdvisor Logs" "$cmd"
}

show_menu() {
  local mode="prod"
  [[ "${DEV_MODE:-0}" == "1" ]] && mode="dev (auto-reload backend)"
  local dc
  dc="$(compose_cmd)"
  echo "=============================="
  echo "  LocalAdvisor Stack Manager"
  echo "=============================="
  echo "Services: backend (8080) | frontend (4173) | postgres-db (5432)"
  echo "Env file: $ENV_FILE"
  echo "Mode: $mode"
  echo "------------------------------"
  echo " 1) Start stack        ($dc up --build -d)"
  echo " 2) Stop stack         ($dc down)"
  echo " 3) Restart stack      ($dc down && $dc up --build -d)"
  echo " 4) View logs          ($dc logs -f)"
  echo " 5) Logs: new terminal (opens logs in a separate window)"
  echo " 6) Database: psql     ($dc exec postgres-db psql -U \${POSTGRES_USER:-postgres} \${POSTGRES_DB:-localadvisor})"
  echo " 7) Toggle dev mode    (use docker-compose.dev.yml for backend auto-reload)"
  echo " 8) Database: JShell Console (ad-hoc Java/JPA queries, Django shell_plus-like)"
  echo " 9) Resync password    (update postgres pwd from $ENV_FILE, then restart backend)"
  echo "10) Exit"
  echo "=============================="
  read -rp "Choice: " choice
}

show_help() {
  echo "LocalAdvisor Stack Manager"
  echo ""
  echo "Usage: $0 [--dev] {menu|start|stop|logs|psql|jshell|-h}"
  echo ""
  echo "Commands:"
  echo "  menu      Interactive menu (default)"
  echo "  start     Start containers (detached). In --dev mode, backend auto-reloads on code changes"
  echo "  stop      Stop and remove containers"
  echo "  logs      Tail logs from all services"
  echo "  psql      Open psql shell into postgres-db"
  echo "  jshell    Open JShell Console with JPA repos pre-imported (new terminal)"
  echo "  -h, --help  Show this help"
  echo ""
  echo "Options:"
  echo "  --dev     Use docker-compose.dev.yml overlay (mounted source + Spring Boot DevTools auto-reload)"
  echo ""
  echo "All commands use: docker compose --env-file $ENV_FILE -f $COMPOSE_FILE [-f $DEV_COMPOSE_FILE]"
}

docker_compose() {
  local files=()
  while IFS= read -r line; do files+=("$line"); done < <(compose_files)
  docker compose --env-file "$ENV_FILE" "${files[@]}" "$@"
}

DEV_MODE=0
if [[ "${1:-}" == "--dev" ]]; then
  DEV_MODE=1
  shift
fi

case "${1:-menu}" in
  -h|--help)
    show_help
    ;;
  menu)
    while true; do
      show_menu
      case "$choice" in
         1)
          docker_compose up --build -d && echo "Stack started."
          open_logs
          open_jshell
          ;;
        2) docker_compose down && echo "Stack stopped." ;;
         3)
          docker_compose down
          docker_compose up --build -d && echo "Stack restarted."
          open_logs
          open_jshell
          ;;
        4) docker_compose logs -f ;;
        5) open_logs ;;
        6)
          echo "Opening psql shell into postgres-db ..."
          docker_compose exec postgres-db psql -U "${POSTGRES_USER:-postgres}" "${POSTGRES_DB:-localadvisor}"
          ;;
        7)
          if [[ "$DEV_MODE" == "1" ]]; then DEV_MODE=0; else DEV_MODE=1; fi
          echo "Dev mode: $DEV_MODE (1=auto-reload backend via $DEV_COMPOSE_FILE)"
          ;;
         8) open_jshell ;;
         9)
          echo "Resyncing postgres password from $ENV_FILE ..."
          source "$ENV_FILE"
          docker_compose exec -T postgres-db psql -U "${POSTGRES_USER:-postgres}" -d "${POSTGRES_DB:-localadvisor}" -c "ALTER USER ${POSTGRES_USER:-postgres} WITH PASSWORD '${DB_PASSWORD}';"
          docker_compose restart backend
          echo "Password resynced and backend restarted."
          ;;
        10) exit 0 ;;
        *) echo "Invalid choice." ;;
      esac
      echo ""
    done
    ;;
  start)  shift; docker_compose up --build -d "$@" ;;
  stop)   shift; docker_compose down "$@" ;;
  logs)   shift; docker_compose logs -f "$@" ;;
  psql)   shift; docker_compose exec postgres-db psql -U "${POSTGRES_USER:-postgres}" "${POSTGRES_DB:-localadvisor}" "$@" ;;
  jshell) open_jshell ;;
  *)      echo "Usage: $0 {menu|start|stop|logs|psql|jshell|-h}" ;;
esac
