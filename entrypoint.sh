#!/bin/bash
set -ex

SOCKET="/var/run/docker.sock"

echo Checking socket

ls -la /var/run

if [ -S "$SOCKET" ]; then
    echo Changing privileges

    #chmod 666 "$SOCKET"

    # 1. Automatically detect host GID from the mounted docker.sock file
    DOCKER_GID=$(stat -c '%g' "$SOCKET")

    # 2. Check if a group with this GID already exists inside the container
    EXISTING_GROUP=$(getent group "$DOCKER_GID" | cut -d: -f1)

    if [ -z "$EXISTING_GROUP" ]; then
        # Group doesn't exist; create docker_host with matching GID
        groupadd -g "$DOCKER_GID" docker_host
        TARGET_GROUP="docker_host"
    else
        TARGET_GROUP="$EXISTING_GROUP"
    fi

    # 3. Add jenkins user to the group
    usermod -aG "$TARGET_GROUP" jenkins
fi

# 4. Drop root privileges and start Jenkins as 'jenkins' user with updated groups
exec setpriv --reuid=jenkins --regid=$(id -g jenkins) --init-groups "$@"