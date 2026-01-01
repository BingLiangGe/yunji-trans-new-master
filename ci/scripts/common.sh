# 加载环境
source /etc/profile
BASE_DIR_WORK_HOME=${WORKSPACE}
BASE_DIR_CI=${BASE_DIR_WORK_HOME}/ci
BASE_DIR_CI_JARS=${BASE_DIR_WORK_HOME}/ci/jars/
BASE_DIR_REMOTE_PATH=/mnt/k8s/data/trans
mkdir -p ${BASE_DIR_CI_JARS}


# 部署主机master信息
PROD_SSH_USER="root"
PROD_SSH_IP="47.112.130.100"
TEST_SSH_USER="root"
TEST_SSH_IP="47.112.134.192"

# 项目模块
arry_jars=("lvxin-boot-server" "acheng-admin" "acheng-app" "acheng-device" "acheng-im" "acheng-lechat" "acheng-multimedia" "acheng-operator" "acheng-push" "acheng-region" "acheng-system" "acheng-trans" "acheng-user" "acheng-gateway" "acheng-config" "acheng-eureka")