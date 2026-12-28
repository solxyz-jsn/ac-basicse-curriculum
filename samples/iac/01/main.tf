terraform {
  required_version = ">= 1.14"
  required_providers {
    local = {
      source  = "hashicorp/local"
      version = "2.5.3"
    }
  }
}

variable "ap_servers" {
  description = "AP サーバーの名前と IP アドレス"
  type        = map(string)
  default = {
    ap1 = "10.0.11.10"
    ap2 = "10.0.11.11"
  }
}

# AP サーバー 1 台ごとの設定ファイル。本物なら、aws_instance などを書く場所
resource "local_file" "ap" {
  for_each = var.ap_servers
  filename = "servers/${each.key}.conf"
  content  = "address=${each.value}\nport=8080\n"
}

# ロードバランサーの設定。AP サーバーの一覧から作るので、AP の後に作られる
resource "local_file" "lb" {
  filename = "servers/lb.conf"
  content  = join("", [for name, file in local_file.ap : "backend ${name} ${var.ap_servers[name]}:8080\n"])
}

output "backends" {
  value = length(local_file.ap)
}
