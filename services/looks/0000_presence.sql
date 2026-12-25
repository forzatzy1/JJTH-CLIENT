CREATE TABLE looks(room TEXT NOT NULL,actor TEXT NOT NULL,session TEXT NOT NULL,head TEXT NOT NULL,tag TEXT NOT NULL,art TEXT NOT NULL,began INTEGER NOT NULL,seen INTEGER NOT NULL,PRIMARY KEY(room,actor)) WITHOUT ROWID;
--> statement-breakpoint
CREATE INDEX expiry ON looks(seen);
