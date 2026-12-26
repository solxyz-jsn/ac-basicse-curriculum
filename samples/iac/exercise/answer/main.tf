terraform {
  required_providers {
    local = {
      source  = "hashicorp/local"
      version = "2.5.3"
    }
  }
}

variable "env" {
  type = string
  validation {
    condition     = contains(["stg", "prod"], var.env)
    error_message = "env は stg か prod にする。"
  }
}

variable "ap_servers" {
  type    = set(string)
  default = ["ap1", "ap2", "ap3"]
}

variable "db_password" {
  type      = string
  sensitive = true
}

# 番号ではなく、名前で見分ける。途中の 1 台を外しても、ほかはずれない
resource "local_file" "ap" {
  for_each = var.ap_servers
  filename = "servers/${each.key}.conf"
  content  = "name=${each.key}\nport=8080\n"
}

# 状態のファイルには、パスワードが残る。本物では、パスワードを
# Secrets Manager などに作らせ、Terraform には場所だけを渡す
resource "terraform_data" "db" {
  input = {
    name     = "orders-${var.env}"
    password = var.db_password
  }
}
