#!/bin/sh
set -eu

portbase=${1:-18237}
case "$portbase" in
    ''|0*|*[!0-9]*) echo "Использование: sh start-wildfly.sh [PORTBASE]" >&2; exit 1 ;;
esac
if [ "${#portbase}" -gt 5 ] || [ "$portbase" -lt 1024 ] || [ "$portbase" -gt 65528 ]; then
    echo "PORTBASE должен быть от 1024 до 65528" >&2
    exit 1
fi

: "${JBOSS_HOME:?Укажите путь к WildFly в JBOSS_HOME}"
project_dir=$(CDPATH= cd "$(dirname "$0")" && pwd)
war="$project_dir/target/lab4.war"
if [ ! -f "$war" ]; then
    war="$project_dir/lab4.war"
fi
if [ ! -f "$war" ]; then
    echo "Сначала выполните mvn clean package" >&2
    exit 1
fi

config="$JBOSS_HOME/standalone/configuration"
if [ ! -f "$config/standalone.xml" ]; then
    echo "В JBOSS_HOME не найдена конфигурация standalone.xml" >&2
    exit 1
fi

# при каждом запуске берём чистую конфигурацию, чтобы не было дубликатов deployment
mkdir -p "$project_dir/.wildfly"
server_dir=$(mktemp -d "$project_dir/.wildfly/run.XXXXXX")
mkdir -p "$server_dir/configuration" "$server_dir/deployments"
for file in "$config/"*.properties; do
    if [ -f "$file" ]; then
        cp "$file" "$server_dir/configuration/"
    fi
done

sed \
    -e 's/name="https" port=/name="https" interface="management" port=/' \
    -e 's/name="ajp" port=/name="ajp" interface="management" port=/' \
    -e 's/name="txn-recovery-environment" port="4712"/name="txn-recovery-environment" interface="management" port="${lab4.txn.recovery.port}"/' \
    -e 's/name="txn-status-manager" port="4713"/name="txn-status-manager" interface="management" port="${lab4.txn.status.port}"/' \
    "$config/standalone.xml" > "$server_dir/configuration/standalone.xml"
cp "$war" "$server_dir/deployments/lab4.war"
touch "$server_dir/deployments/lab4.war.dodeploy"

echo "Конфигурация и журнал: $server_dir"
exec "$JBOSS_HOME/bin/standalone.sh" -b 0.0.0.0 -bmanagement=127.0.0.1 \
    -Djboss.server.base.dir="$server_dir" \
    -Djboss.socket.binding.port-offset=0 \
    -Djboss.http.port="$portbase" \
    -Djboss.https.port="${WILDFLY_HTTPS_PORT:-$((portbase + 1))}" \
    -Djboss.management.http.port="${WILDFLY_MANAGEMENT_PORT:-$((portbase + 2))}" \
    -Dlab4.txn.recovery.port="${WILDFLY_TX_RECOVERY_PORT:-$((portbase + 3))}" \
    -Dlab4.txn.status.port="${WILDFLY_TX_STATUS_PORT:-$((portbase + 4))}" \
    -Djboss.ajp.port="${WILDFLY_AJP_PORT:-$((portbase + 5))}" \
    -Djboss.management.https.port="${WILDFLY_MANAGEMENT_HTTPS_PORT:-$((portbase + 6))}" \
    -Dlab4.variant="${LAB4_VARIANT:-566641}"
