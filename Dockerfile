FROM foreveranoobie/jenkins-greeting:1.0.0

USER root

# Install Docker CLI and util-linux (provides setpriv)
RUN apt-get update && \
    apt-get install -y ca-certificates curl gnupg util-linux && \
    install -m 0755 -d /etc/apt/keyrings && \
    curl -fsSL https://download.docker.com/linux/debian/gpg | gpg --dearmor -o /etc/apt/keyrings/docker.gpg && \
    chmod a+r /etc/apt/keyrings/docker.gpg && \
    echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/debian bookworm stable" | \
    tee /etc/apt/sources.list.d/docker.list > /dev/null && \
    apt-get update && \
    apt-get install -y docker-ce-cli

# Copy entrypoint script
COPY entrypoint.sh /entrypoint.sh
RUN chmod +x /entrypoint.sh

# Keep container running as root initially so entrypoint can run usermod
USER root

ENTRYPOINT ["/entrypoint.sh", "/usr/bin/tini", "--", "/usr/local/bin/jenkins.sh"]