# Java / PostgreSQL 構成

Podman と Compose で Java と PostgreSQL のローカル開発環境を作成します。

## 必要条件

Podman と docker-compose または podman-compose がインストール済みか確認します。
Java と PostgreSQL はコンテナイメージで提供されます。

## STEP1 : セットアップ

このレポジトリを `git clone` します。

```sh
$ git clone https://github.com/ysjj/compose-java-postgres.git 
$ cd compose-java-postgres
```

## STEP2 : Dockerfile

このリポジトリには以下の Dockefile を含めています。

- `app/Dockerfile` : Java (Eclipse Temurin 25) + Maven 3.9 の実行環境。
    デフォルトでは何もせず永眠します(sleep infinity)。
- `db/Dockerfile`  : PostgreSQL 18 の実行環境。
    デフォルトでは PostgreSQL サーバが起動します。

## STEP3 : compose.yml

このリポジトリの compose.yml には以下のサービスを定義しています。

- `app`
    - 公開ポート: 8080 - Spring Boot や Tomcat 向けにデフォルトで公開しています。
- `db`
    - 公開ポート: なし - `app` サービス専用とするためデフォルトで公開しません。

## STEP 4 : Compose によるサービスの構築と実行

1. プロジェクトのディレクトリで `podman compose up -d` を実行し、サービスを起動します。

2. `podman compose exec -it app bash` コマンドは、
    `app` サービス内で `bash` を実行します。

3. `podman compose exec -it db psql -U postgres` コマンドは、
    `db` サービス内で `psql` を実行し `postgres` ユーザで PostgreSQL サーバに接続します。
