CREATE TABLE IF NOT EXISTS posts(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT not null,
    text varchar(131) NOT NULL,
    tags TEXT,
    likesCount INTEGER
);

CREATE TABLE IF NOT EXISTS comments(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    text TEXT NOT NULL,
    postId INTEGER REFERENCES posts(id)
);
