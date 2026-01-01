#!/bin/bash
set -e
source $(dirname $0)/common.sh

# 参数解析
env=""
action=""
module=""
project=""
replicas=""
aliyuncs_registry=""
COMMANDLINE="$*"

# 初始化
init() {
  echo "CommandLine: $COMMANDLINE"
  echo "WorkHome: ${BASE_DIR_WORK_HOME}"
  for COMMAND in $COMMANDLINE
  do
      key=$(echo $COMMAND | awk -F"=" '{print $1}')
      val=$(echo $COMMAND | awk -F"=" '{print $2}')
      case $key in
          --action)
              action=$val
          ;;
          --env)
              env=$val
          ;;
          --project)
              project=$val
          ;;
          --module)
              module=$val
          ;;
          --replicas)
              replicas=$val
          ;;
          --aliyuncs_registry)
              aliyuncs_registry=$val
          ;;
      esac
  done
}

check() {
   echo "Check action=$action env=$env project=$project module=$module replicas=$replicas aliyuncs_registry=$aliyuncs_registry"
   if [ -z "$action" ];then
      echo "部署操作不能为空." && exit 1
   fi
   if [ -z "$env" ];then
      echo "部署环境不能为空." && exit 1
   fi
   if [ -z "$project" ];then
      echo "项目名称不能为空." && exit 1
   fi
   if [ -z "$aliyuncs_registry" ];then
      echo "镜像仓库没设置" && exit 1
   fi
   if [ -z "$replicas" ];then
      replicas=1
      echo "副本数默认为1."
   fi
}

# 打包编译
build_project() {
  if [ "$module" = "ALL" ]; then
    mvn clean package -DskipTests
    for ((i = 0; i < ${#arry_jars[@]}; i++)); do
      JAR_NAME=${arry_jars[i]}
      CI_DIR_JAR=`find ${BASE_DIR_WORK_HOME} -name "${JAR_NAME}.jar" |grep /target/`
      echo "${CI_DIR_JAR}"
      cp ${CI_DIR_JAR} ${BASE_DIR_CI_JARS}
    done;
  else
    mvn package -pl ${module} -am -Dmaven.test.skip=true
    CI_DIR_JAR=`find ${BASE_DIR_WORK_HOME} -name "${module}.jar" |grep /target/`
    cp ${CI_DIR_JAR} ${BASE_DIR_CI_JARS}
  fi
}

# 打包镜像
build_docker() {
  JAR_NAME=$1
  IMG_FULL_NAME=$2
  docker build --build-arg JAR_NAME="${JAR_NAME}" -t ${IMG_FULL_NAME} -f ${BASE_DIR_CI}/images/Dockerfile .
  docker tag ${IMG_FULL_NAME} ${IMG_FULL_NAME}
  docker push ${IMG_FULL_NAME}
  docker rmi ${IMG_FULL_NAME}
}

# 编排yaml文件
build_yaml() {
  JAR_NAME=$1
  IMG_FULL_NAME=$2
  deploy_file=${BASE_DIR_CI}/tasks/deploy.yaml
  deploy_module_file=${BASE_DIR_CI}/tasks/deploy-${JAR_NAME}.yaml
  if [ -f "${deploy_module_file}" ];then
    sed -i "s#{{IMAGE_${JAR_NAME}}}#${IMG_FULL_NAME}#g" ${deploy_module_file}
    sed -i "/deployment-area/ r $deploy_module_file" ${deploy_file}
  else
    echo "Error: No file named $deploy_module_file was found."  && exit 1
  fi
  if [ "$env" = "prod" ]; then
    sed -i "s#{{spring.profiles.active.env}}#--spring.profiles.active=prod#g" ${deploy_file}
  else
    sed -i "s#{{spring.profiles.active.env}}#--spring.profiles.active=test#g" ${deploy_file}
  fi
}

# 构建镜像
build_images() {
  IMG_TAG=`date "+%Y%m%d%H%M%S"`
  if [ "$module" = "ALL" ]; then
    for ((i = 0; i < ${#arry_jars[@]}; i++)); do
      JAR_NAME=${arry_jars[i]}
      IMG_FULL_NAME="${aliyuncs_registry}/${project}:${JAR_NAME}-${IMG_TAG}"
      build_docker ${JAR_NAME} ${IMG_FULL_NAME}
      build_yaml ${JAR_NAME} ${IMG_FULL_NAME}
    done;
  else
    JAR_NAME=${module}
    IMG_FULL_NAME="${aliyuncs_registry}/${project}:${JAR_NAME}-${IMG_TAG}"
    build_docker ${JAR_NAME} ${IMG_FULL_NAME}
    build_yaml ${JAR_NAME} ${IMG_FULL_NAME}
  fi
}

# 部署
deploy() {
  echo "开始部署：$project-$env"
  SSH_USER=$1
  SSH_IP=$2
  BASE_DIR_REMOTE_HOST=${BASE_DIR_REMOTE_PATH}/${project}
  ssh ${SSH_USER}@${SSH_IP} "mkdir -p ${BASE_DIR_REMOTE_HOST}"
  scp -r ${BASE_DIR_CI}/tasks/deploy.yaml ${SSH_USER}@${SSH_IP}:${BASE_DIR_REMOTE_HOST}/deploy.yaml
  ssh ${SSH_USER}@${SSH_IP} "kubectl apply -f ${BASE_DIR_REMOTE_HOST}/deploy.yaml"
}


# 部署测试
deploy_test() {
  deploy ${TEST_SSH_USER} ${TEST_SSH_IP}
}

# 部署生产
deploy_prod() {
  deploy ${PROD_SSH_USER} ${PROD_SSH_IP}
}

# 回滚
deploy_rollout(){
  echo "开始回滚操作：$project-$env"
  for ((i = 0; i < ${#arry_jars[@]}; i++)); do
    JAR_NAME=${arry_jars[i]}
    if [ "$env" = "prod" ]; then
      ssh ${PROD_SSH_USER}@${PROD_SSH_IP} "kubectl rollout undo deployment ${JAR_NAME}"
    else
      ssh ${TEST_SSH_USER}@${TEST_SSH_IP} "kubectl rollout undo deployment ${JAR_NAME}"
    fi
  done;
}

# 执行入口
init
check
case $action in
    deploy)
      build_project
      build_images
      deploy_$env
    ;;
    rollout)
      deploy_rollout
    ;;
esac