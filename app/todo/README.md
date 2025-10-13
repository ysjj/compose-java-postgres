# Spring Boot を使った ToDo アプリケーション

Qiita 記事[【Java】Spring Bootを使ったToDoアプリケーションを作成しよう](https://qiita.com/aki_number16/items/4ce2c61297e6754928ce)
に取り組みます。

## 変更点

### ①イントロダクション

#### アーキテクト

- Java のバージョンは 17 ではなく 25 を使います。
    最新です。
- データベースには MySQL ではなく PostgreSQL を使います。
    趣味です。
- エディタには Eclipse ではなく VSCode を使います。
    試行です。

### ②設計

項目名、完了メッセージやバリデーションメッセージなど
日本語を使います。

#### URL設計

Rails風味を強めます。趣味です。

接頭辞は単数形: `task` ではなく複数形: `tasks` を使います。

| 動詞          | URLパターン            | 画面名/処理名          | 備考                         |
| ---           | ---                    | ---                    | ---                          |
| `GET`         | `/tasks`               | タスク一覧表示画面     |                              |
| `GET`         | `/tasks/new`           | タスク新規登録画面     | `/task/add` から変更         |
| `GET`         | `/tasks/confirm`       | タスク新規確認画面     |                              |
| `POST`        | `/tasks`               | タスク新規保存処理[^1] | `/task/save` から変更        |
| `GET`         | `/tasks/{id}/edit`     | タスク変更画面         | `/task/edit` から変更        |
| `GET`         | `/tasks/{id}/confirm`  | タスク変更確認画面     | `/task/confirm` から変更     |
| `POST`        | `/tasks/{id}`          | タスク変更保存処理[^1] | `/task/save` から変更        |
| `GET`         | `/tasks/complete`      | タスク完了画面         |                              |
| `GET`         | `/tasks/confirmDelete` | タスク削除確認画面     | `/task/delete` から変更      |
| `DELETE` [^2] | `/tasks/{id}`          | タスク削除処理[^1]     | `POST /task/delete` から変更 |

[^1]: 「画面名はなし・不明」とされている動詞・URLパターンにも処理名を与えています。
[^2]: 構成に `spring.mvc.hiddenmethod.filter.enabled=true`  を加え、
      入力フィールドに型:`hidden`で名前:`_method`と値:`delete` を加えた形で実装します。

#### DB設計

- プライマリキー(タスクID) は `id` とします。
- カラム名は snake case (underscore) で揃えます。
    - ユーザID は `userId` ではなく `user_id` とします。
    - 削除フラグは削除日とした上で `deleteFlg` ではなく `deleted_at` とします。

### ③実装方針と環境構築

#### ファイル構成

- アプリ名は `tutorialTodoApplication` ではなく `todoApplication` とします。
- パッケージ名は `com.example.demo` ではなく `jp.example.todo` とします。
    日本人は `com` より `jp` を積極的に使っておこう! という謎のこだわりです。
- 定数クラスは `c.e.d.c.Constants` ではなく `j.e.t.Messages` とします。
    メッセージ定義のみのため。

#### 環境構築

Podman + Compose と Dev Container で環境構築しました。

Spring Initializr で選択する依存関係:

- JDBCドライバには「SQL > MySQL Driver」ではなく「SQL > PostgreSQL Driver」を選択します。
    MySQL ではなく PostgreSQL を使うため。
- 「I/O > Validation」を選択します。
    ⑤新規登録機能の作成 で必要となるため。
- 「開発者ツール > Spring Boot DevTools」を選択します。
    VSCode でファイルを保存した時にアプリを自動再起動させるため。

#### スキーマ・テーブルの作成

スキーマの作成はコンテナ `db` サービスに[初期化スクリプト](../../db/initdb.d/init-todo.sh)を
追加することで、サービスの起動時に行われるようにします。

#### テーブル作成

##### マイグレーション管理

Flyway を使い、DDL はマイグレーションファイルとして管理します。

pom.xml の `dependencies` に以下を追記します。

```xml
		<dependency>
			<groupId>org.flywaydb</groupId>
			<artifactId>flyway-database-postgresql</artifactId>
		</dependency>
```

Spring Boot の依存関係で「SQL > Flyway Migration」を選択すると、
少なくとも spring boot 3.5.6 では、
`artifactId` に flyway-database-postgresql ではなく flyway-core が追加されます。

ですが、[Flyway V10 以降はモジュラー化されており](https://github.com/flyway/flyway/issues/3780)
DB 毎の `artifactId` が必要となっています。

##### MySQL と PostgreSQL の違い

- MySQL はテーブル作成時に `CHARACTER SET` が指定できますが、
    PostgreSQL はテーブル作成時には指定できないので
    データベース作成時に `ENCODING` を指定します。
- MySQL は `ON UPDATE CURRENT_TIMESTAMP` 句で自動更新カラムを定義することができますが、
    PostgreSQL はできないのでトリガーを設定します。

トリガー設定:

```sql
CREATE FUNCTION auto_update_updated_at() RETURNS TRIGGER AS $$
    BEGIN
        IF NEW.updated_at = OLD.updated_at THEN
            NEW.updated_at = CURRENT_TIMESTAMP;
        END IF;
        RETURN NEW;
    END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER auto_update_updated_at
    BEFORE UPDATE ON tasks
    FOR EACH ROW
    EXECUTE FUNCTION auto_update_updated_at()
;
```

### ④一覧機能の作成

#### Controller クラス

- アノテーションの `value` は省略可能なので省略します。
- メソッド名は `showTask` ではなく `index` とします。
    Rails風です。
- コンストラクタ インジェクションは用いず、フィールド インジェクションで揃えます。
- service オブジェクトを保持するフィールド名は `taskService` ではなく `service` とします。
    単純化です。
- 画面に渡すタスク一覧のモデル属性名は `taskList` ではなく `tasks` とします。
    単純化です。

#### Service クラス

- repository オブジェクトを保持するフィールド名は `taskRepository` ではなく `repository` とします。
    単純化です。

#### Repository クラス

- mapper オブジェクトを保持するフィールド名は `taskMapper` ではなく `mapper` とします。
    単純化です。

#### Entity クラス

- テーブル設計に準じて
    - タスクIDは `taskId` ではなく `id` とします。
    - `boolean` の削除フラグ `deleteFlg` ではなく `LocalDateTime` の削除日時 `deletedAt` とします。

#### html

- `html` の `lang` 属性は "en" ではなく "ja" とします。
    参照記事の HTML は基本的に英語で書かれていますが、
    何故か時々「未着手」のように日本語を混ぜていますね。
- 使用する bootstrap のバージョンは '5.3.0' ではなく '5.3.8' とします。
    [jsdelivr.comで確認](https://www.jsdelivr.com/package/npm/bootstrap)した、
    最新です。
- `tr` の属性は `th:each="task : ${tasks}" th:object="${task}` とします。
    `tasks` は controller の実装と合わせます。
    個々の要素は単数形です。
- `deadline` の出力書式は `yyyy/MM/dd HH:mm` ではなく `yyyy-MM-dd HH:mm` とします。
    年月日の区切りを `/` ではなく `-` を用います。
    趣味です。
- ステータスの出し分けは条件演算子ではなくメッセージ式とリテラル置換を用います : `#{|task.status.*{status}|}`。
    前処理式を組み合わせた `#{task.status.__*{status}__}` より見た目が良いですね。
    事前に messages.properties を作成し、`task.status.1=未着手` などを記載しておきます。
    多言語化にも利用できますね。
- edit と delete のリンク先は URL 設計に準じて変えます。

#### 動作確認

- ダミーデータを登録する SQL は [db/seeds/todo.sql](../../db/seeds/todo.sql) として保存しておきます。

### ⑤新規登録機能の作成

#### Controller クラス

- 登録画面:
    - メソッド名は `showForm` ではなく `newly` とします。
        Rails風です。`new` は予約語で使えないので副詞にしました。
    - モデル属性名は `taskForm` ではなく `task` とします。
        Rails風です。
- 確認画面:
    - メソッド名は `showConfirmForm` ではなく `confirm` とします。
        単純化です。
    - 引数名 `taskForm` は `form` とします。
        単純化です。
    - `form` 引数に `@ModelAttribute("task")` を付けます。
        登録画面で用いたモデル属性名に合わせるため。
        `BindingResult` にも影響し、
        Thyemleaf の式オブジェクト `#fields` や属性 `th:errorclass` でエラー判定できます。
        デフォルトはクラス名を lowerCameCase した `taskForm` が用いられ、
        参照記事はこちらを使用しています。
    - `form` 引数の検証アノテーションは `@Validated` ではなく `@Valid` とします。
        検証グループ指定を使用しないため。
    - 参照記事では `return` 前に、モデルにフォームを格納していますが不要です。
        デフォルトの `taskForm` が `BindingResult` を介して利用できるため。
    - `model` 引数は未使用なので受け取りません。
        上述の `@ModelAttribute` によりフォームは自動的にテンプレートから参照できます。
- 保存処理:
    - メソッド名は `saveTask` ではなく `create` とします。
        Rails風です。
- 完了画面:
    - メソッド名は `showCompletePage` ではなく `complete` とします。
        単純化です。

##### モデル属性メソッド : `resourcePath`

`tasks/confirm` テンプレートは⑥変更機能と共有します。

参照記事では登録と変更の確認画面URLは同じ `/task/confirm` ですが、
ここでは登録と変更で確認画面URLが `/tasks/confirm` と `/tasks/{id}/confirm` で異なります。

また保存処理URL についても同様で、参照記事では `/tasks/save` と共通ですが、
ここでは `/tasks` と `/tasks/{id}` と異なります。

単純には `tasks/confirm` テンプレートに記載する保存処理URLに相対パス `"."` を用いれば
`/tasks/` と `/tasks/{id}/` が得られますが、末尾に '/' が付いたものになります。

この末尾 '/' を避けるために `resourcePath` メソッドをモデル属性として追加しています。

末尾 '/' があっても `@PostRequest` アノテーションの `value` を '/' 終わりにして済ませることもできます。

趣味です。

なお Spring MVC の `@RequestMapping` 系アノテーションが末尾 '/' 有無を区別するようになったのは
[Spring Boot 3.0 での変更](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide#spring-mvc-and-webflux-url-matching-changes)
のようです。

##### フォーム Bean 名

テンプレートでフォームを `taskForm` ではなく `task` として扱おうとして、
当初は `@ModelAttribute` を用いず `model.addAttribute("task", form)` としていました。
ですが、これでは確認画面で `#fields` や `th:errorclass` でエラー判定できず、
`@ModelAttribute` に辿り着くまでずいぶんかかりました。

`@Valid` と `BindingResult`、
それから Thyemleaf の `#fields` や `th:errorclass` が
どのように協調しているのか理解するのに時間を要しました。

#### Form クラス

- `deadline` フィールドには `@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")` アノテーションを追加します。
    テンプレートで `th:value` と `th:field` のどちらを使うにしても
    デフォルト形式は入力フィールドの型 `datetime-local` と合わず、
    入力値が復帰しません。
- `updatedAt` フィールドには `@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS")` アノテーションを追加します。
    これでテンプレートで `th:value` と `th:field` のどちらを使用しても支障ありません。
    PostgreSQL の `TIMESTAMP` の精度はマイクロ秒なので実際のところ秒未満は `SSSSSS` で十分ですが、
    Java 上の最大精度を指定します。
- messages.properties はプレースホルダーを使用します。
    ```ini
    # 抜粋
    task.title=タイトル
    task.description=説明
    task.deadline=締切

    NotBlank={0}を入力してください。
    NotNull={0}を入力してください。
    Size={0}は{1}文字以内で入力してください。
    ```

`${#locale.language}` が `ja` として、
`@DateTimeFormat` なしの `LocalDateTime` の出力形式について確認したところ、
`th:value` は `yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS` 形式、
`th:field` は `yyyy/MM/dd HH:mm` 形式で出力されました。

参照記事の confirm.html で `updatedAt` のみ `th:field` ではなく `th:value` を使用している
理由がこれで分かりました。
`th:value` であれば上述のアノテーションがなくとも楽観ロックは機能しそうです。
ですが、`th:field` を使用している `deadline` については参照記事のままでは入力復帰できないように思えます。
何か見落しているのでしょうか。

#### Service クラス

- `convertToTask` メソッド
    - インターフェースではなく実装クラスの `private static` とします。
        公開する理由がありません。
    - メソッド名は `toEntity` とします。
        Form クラスの[外部メソッド](https://www.refactoring.com/catalog/introduceForeignMethod.html)という扱いです。
- 完了メッセージは英語ではなく日本語にしています。
- 定数の `ERROR` と `ILLEGALARGUMENTEXCEPTION_ERROR` は使用されないので定義しません。
    参照記事ではどうしてエラーメッセージだけ日本語にしているのか不思議でしたが、未使用だからでしょうか。
- `completeMessage` は使用せず直接 `return` します。
    一時変数があるとデバッグ時に有用ですが、これはあまりに冗長です。

#### MyBatis

- `save` ではなく `create` とします。
    Rails風です。
    Rails にも `save` がありますが、INSERT / UPDATE 兼用です。
- `created_at` / `updated_at` / `deleted_at` はデフォルトに委ねます。
    参照記事では明示していますが理由は説明されていません。不思議です。
    参照記事の `deleteFlg` もカラムに `NOT NULL DEFAULT 0` 制約が
    設けられていて良そうに思います。

#### html

- 登録画面:
    - `input` 要素:
        - `placeholder` 属性は見出しと変わらないので省略します。
        - `th:errorclass="is-invalid` 属性を追加します。
            検証エラー時に対象入力欄を赤色などで強調表示するためです。
        - `th:value` ではなく `th:field` に揃えます。
- 確認画面:
    - `form` 要素の `th:action` 属性値は Controller クラスで触れた `resourcePath` を用います。
- 完了画面: 特になし

参照記事では `th:value` を説明しつつ確認画面では `th:field` を使っています。
`th:field` は `th:value` と比べると `value` 属性に加えて
`name` 属性と `id` 属性を生成し Spring の変換サービスを通す[^thymeleafspring>createing-form>inputs]点が
異なります。
変換サービスに関しては `th:value` でも
[二重波括弧記法](https://www.thymeleaf.org/doc/tutorials/3.1/thymeleafspring.html#double-brace-syntax)
を使えば利用できるようです。

[^thymeleafspring>createing-form>inputs]: Tutorial: Thymeleaf + Spring > [6.2 Inputs](https://www.thymeleaf.org/doc/tutorials/3.1/thymeleafspring.html#inputs)

参照記事が `the:field` を使いつつ `name` 属性も明記しているのは HTML linter の警告対策でしょうか。

### ⑥変更機能の作成

#### Controller クラス

- 変更画面:
    - 変更対象のタスクIDは
        要求パラメータではなく `@GetMapping("/tasks/{id}/edit)` として
        パス パラメータで受け取ります。
        Rails風です。
    - メソッド名は `showEditForm` ではなく `edit` とします。
        Rails風です。
- 確認画面:
    - `confirm` メソッドの `@GetMapping` に `"/tasks/{id}/confirm"` を追加します。
        タスクIDはフォームでも受け取っており、
        本来はフォーム値をパス パラメータで上書きする、
        または一致検証すべきですが、
        省略しています。
        手抜きです。
- 保存処理:
    - `update` メソッドを設けます。
        Rails風です。
        `confirm` と同様にタスクIDのパス パラメータとフォーム値の整合性を検証すべきですが、
        省略しています。手抜きです。
        中身は `create` を呼び出すだけです。

#### Service クラス

- `getTask` ではなく `get` とします。必要十分です。
- `convertToTaskForm` メソッド
    - インターフェースではなく実装クラスの `private static` とします。
        `convertToTask` メソッドと同様、公開する理由がありません。
    - メソッド名は `fromEntity` とします。
        `toEntity` メソッドと同様、Form クラスの外部メソッドという扱いです。
- `save` メソッド:
    - `completeMessage` は省略します。あまりに冗長です。
        参照記事では定数を含めて変数以外は `return` 値としないという縛りでも設けているのでしょうか。。。
    - 「更新0件なら楽観ロックエラー」ではなく「更新1件なら更新成功」とします。
        更新1件以外はエラーです。

#### Repository クラス

- `getTask` ではなく `findById` とします。
    Rails風または `CrudRepository` 風です。

#### MyBatis

- `id="update"`:
    - SQL文にも条件に `deleted_at IS NULL` を加えます。
        `deleteFlg = 0` 相当です。
        参照記事に含まれていない理由は不明です。
    - `updated_at` の更新はトリガーに委ねます。
        参照記事では MySQL かつ `ON UPDATE CURRENT_TIMESTAMP` 制約を設けた上で
        カラムを明記していますが理由は不明です。

#### html

- 変更画面:
    - 状態テキストは index.html と同様に `th:text=#{task.status.1}` を使います。
- 確認画面
    - 状態テキストは index.html と同様に `th:text=#{|task.status.*{status}|}` を使います。
    - `updatedAt` には `th:value` ではなく `th:field` を使います。
        [[⑤登録のFormクラス](#form-クラス)]参照。

### ⑦削除機能の実装

#### Controller クラス

- 確認画面:
    - URL は `/task/delete` ではなく `/tasks/{id}/confirmDelete` とします。
        確認画面なので。
    - メソッド名は `showDeleteForm` ではなく `confirmDelete` とします。
        機能を表します。
    - タスクIDは要求パラメータではなくパス パラメータで受け取ります。
        Rails風です。
- 削除処理:
    - 要求マッピングは `@PostMapping` ではなく `@DeleteMapping` とします。
        Rails風です[^2]。
    - URLとタスクIDは確認画面に準じて `/tasks/{id}` とパス パラメータとします。

#### Service クラス

特になし。

#### Repository クラス

- メソッド名は `delete` ではなく `destroy` とします。
    Rails風です。

#### MyBatis

- `id="delete"` は `DELETE` 文ではなく
    `UPDATE` 文で `deleted_at` を `CURRENT_TIMESTAMP` で更新します。

参照記事では `deleteFlg` を設けて `id="findAll"` や `id="getTask"` で
`deleteFlg = 0` を条件にしているにも関わらず `DELETE` 文で削除します。
`deleteFlg = 1` で更新する論理削除が実装されていません。

機能拡張の課題向けだとしてもマイグレーション自体も取り組む課題となりそうなので
やはりどうして `deleteFlg` を導入したのか不可解です。

#### html

- 確認画面:
    - `input[type="hidden"]` は設けません。未使用です。
        `updatedAt` は楽観ロックのためにあっても良さそうですが、
        参照記事内でも使っていません。
    - `input[type="hidden" name="_method" value="delete"]` で
        HTTP DELETE メソッドを模しています[^2]。
    - 状態は `th:text="#{|task.status.*{status}|}` とします。

### ⑧戻る機能の実装

#### Controller クラス

- エンドポイントURLは `/tasks/{id}/backToEdit` を加えます。
    変更画面URL向けです。
- メソッド名は `backToEditPage` ではなく `backToEdit` とします。
    本実装の他のメソッドに合わせると末尾の `Page` は冗長です。
- `form` 引数に `@ModelAttribute("task")` を付けます。
    他と同様です。
- `model` 引数は未使用なので削除します。
    他と同様です。

#### html

- 戻るフォームの `th:action="@{/task/back}"` は `action="backToEdit"` とします。
    相対パスを用いることで登録画面と変更画面のURLの違いが吸収できます。
    あえて絶対パスを用いるなら `th:action="|${requestPath}/backToEdit|"` とします。

### ⑨例外処理の実装

- `GlobalAdivceController` ではなく `ExceptionController` とします。
    名が体を表わすため。
- メソッド名は `handleException` で揃えます。
    アノテーションかつメソッド オーバーロードで特定できるため。
- model 属性名は `"errorMessage"` ではなく `"message"` とします。
    エラーページなので自明です。
- エラーメッセージは `Messages` クラスに定数を設けます。
    設けない理由がありません。
- テンプレートは `task` ではなくルートに置きます。
    グローバルなページのため。

どうもテンプレート `error` とモデル属性 `"messsage"` の組み合わせは
Spring Security のデフォルトのようで、上述通り実装すると
参照記事の `handleIllegalArgumentException` は不要でした。

#### 動作確認

- `DataAccessException` :
    `TasksMapper.xml` の SQL を不正なものに修正し、
    その SQL を使用するページへアクセスすることで発生します。
- その他例外 : 不正なタスクID で変更画面にアクセスすることで
    `NullPointerException` が発生します。

### その他

### a 要素の type 属性

参照記事では `a` 要素に `type` 属性に `button` を指定していますが、
どのようのな意味があるのか良く分かりません。

[MDN によると](https://developer.mozilla.org/ja/docs/Web/HTML/Reference/Elements/a#type)
MIME タイプを指定するものということなので `button` は適切そうに思えません。

[Bootstrapで](https://getbootstrap.com/docs/5.3/components/buttons/#button-tags)
別の意味が割り当てられているかと思いましたが、もしかすると `role` 属性と取り違えているのかもしれません。

### Task テーブルのユーザIDカラム

未使用です。理由は不明です。
機能拡張の課題向けだとしてもマイグレーション自体も取り組む課題となりそうなので
やはりどうして `userId` を導入したのか不可解です。
