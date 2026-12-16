-- 旧CRUD用データ
INSERT INTO student (id, name, age)
VALUES
    (1, '山田太郎', 25),
    (2, '鈴木一朗', 30),
    (3, '田中花子', 22);

-- 受講生管理用データ
INSERT INTO students
(id, name, furigana, nickname, email, city, age, gender, remark, is_deleted)
VALUES
    (1, '山田太郎', 'ヤマダタロウ', 'タロ', 'taro@example.com', '東京', 25, '男性', '', false),
    (2, '鈴木一朗', 'スズキイチロウ', 'イチ', 'ichiro@example.com', '大阪', 30, '男性', '', false),
    (3, '田中花子', 'タナカハナコ', 'ハナ', 'hana@example.com', '北海道', 22, '女性', '', false),
    (4, '佐藤次郎', 'サトウジロウ', 'ジロ', 'jiro@example.com', '奈良', 36, '男性', '', false),
    (5, '高橋美咲', 'タカハシミサキ', 'ミサ', 'misa@example.com', '京都', 42, '女性', '', true);
ALTER TABLE student ALTER COLUMN id RESTART WITH 4;
ALTER TABLE students ALTER COLUMN id RESTART WITH 6;
