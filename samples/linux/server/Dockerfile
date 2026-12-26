FROM almalinux/10-init:10.3-20261116
RUN dnf install -y --setopt=install_weak_deps=False cronie diffutils less openssh-clients openssh-server sudo tzdata \
 && dnf clean all
RUN ln -sf /usr/share/zoneinfo/Asia/Tokyo /etc/localtime && echo 'LANG=C.UTF-8' > /etc/locale.conf \
 && echo 'export LANG=C.UTF-8' > /etc/profile.d/lang.sh
# app: アプリを動かす利用者 / sato: app グループに入っている担当者 / tanaka: 入っていない人
RUN useradd --system --shell /sbin/nologin app \
 && useradd -G app sato && useradd tanaka \
 && echo 'sato ALL=(ALL) NOPASSWD: ALL' > /etc/sudoers.d/sato && chmod 440 /etc/sudoers.d/sato
COPY order.sh monthly-report.sh /opt/order/bin/
COPY order.conf /opt/order/conf/
COPY order.service /etc/systemd/system/
COPY order.tmpfiles /etc/tmpfiles.d/order.conf
COPY make-log.sh /tmp/
RUN chown -R root:app /opt/order && chmod 750 /opt/order /opt/order/bin /opt/order/conf /opt/order/bin/*.sh \
 && chmod 640 /opt/order/conf/order.conf \
 && mkdir -p /usr/share/order && bash /tmp/make-log.sh > /usr/share/order/app-20261218.log && rm /tmp/make-log.sh \
 && systemctl enable sshd crond order
