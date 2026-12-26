terraform {
  required_providers {
    local = {
      source  = "hashicorp/local"
      version = "2.5.3"
    }
  }
}

# DB の代わり。本物の RDS でも、ストレージの暗号化を後から有効にすると、作り直しになる
resource "terraform_data" "orders_db" {
  input            = { name = "orders", size_gb = 100 }
  triggers_replace = "encrypted=false"
}

resource "local_file" "ap" {
  count    = 3
  filename = "servers/ap${count.index + 1}.conf"
  content  = "port=8080\n"
}
