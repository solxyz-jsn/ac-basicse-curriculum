terraform {
  required_providers {
    local = {
      source  = "hashicorp/local"
      version = "2.5.3"
    }
  }
}

# #region variables
variable "env" {
  type = string
  validation {
    condition     = contains(["stg", "prod"], var.env)
    error_message = "env は stg か prod にする。"
  }
}

variable "ap_count" {
  type = number
}

variable "backup_days" {
  type = number
  validation {
    condition     = var.env != "prod" || var.backup_days >= 14
    error_message = "本番のバックアップは、14 日以上にする。"
  }
}

variable "db_password" {
  type      = string
  sensitive = true
}
# #endregion variables

# 環境ごとの違いは、変数だけにする。ここに if を増やさない
resource "local_file" "app" {
  filename = "out/app-${var.env}.conf"
  content  = "env=${var.env}\nap_count=${var.ap_count}\nbackup_days=${var.backup_days}\n"
}

resource "terraform_data" "db" {
  input = {
    name     = "orders-${var.env}"
    password = var.db_password
  }
}
