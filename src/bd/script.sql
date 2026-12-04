CREATE TYPE nome_nota AS ENUM ('C', 'CS', 'D', 'DS', 'E', 'F', 'FS', 'G', 'GS', 'A', 'AS', 'B');
CREATE TYPE tipo_modo_escala AS ENUM ('MAIOR', 'MENOR');
CREATE TYPE tipo_forca AS ENUM ('PPP', 'PP', 'P', 'MP', 'MF', 'F', 'FF', 'FFF');
CREATE TYPE tipo_categoria AS ENUM ('ALEGRE', 'TRISTE', 'TERNA', 'DRAMATICA', 'MAJESTOSA');

CREATE TABLE compositor (
	id SERIAL PRIMARY KEY,
	nome VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE partitura (
	id SERIAL PRIMARY KEY,
	titulo VARCHAR(200) NOT NULL,
	id_compositor INT,
	CONSTRAINT fk_partitura_compositor FOREIGN KEY (id_compositor)
		REFERENCES compositor(id)
);

CREATE TABLE compasso (
	id SERIAL PRIMARY KEY,
	id_partitura INT NOT NULL,
	sequencia INT NOT NULL,
	divisions INT NOT NULL CHECK (divisions > 0),
	acidentes INT NOT NULL CHECK (acidentes BETWEEN -7 AND 7),
	modo_escala tipo_modo_escala,
	andamento REAL NOT NULL CHECK (andamento > 0),
	forca tipo_forca NOT NULL,
	tempos INT NOT NULL CHECK (tempos > 0),
	CONSTRAINT fk_compasso_partitura FOREIGN KEY (id_partitura)
		REFERENCES partitura(id) ON DELETE CASCADE,
	UNIQUE (id_partitura, sequencia)
);

CREATE TABLE nota (
	id SERIAL PRIMARY KEY,
	id_compasso INT NOT NULL,
	sequencia INT NOT NULL,
	nome nome_nota NOT NULL,
	oitava INT NOT NULL CHECK (oitava BETWEEN 0 AND 9),
	mao INT NOT NULL CHECK (mao BETWEEN 0 AND 2),
	duracao REAL NOT NULL CHECK (duracao >= 0),
	acorde BOOLEAN NOT NULL,
	CONSTRAINT fk_nota_compasso FOREIGN KEY (id_compasso)
		REFERENCES compasso(id) ON DELETE CASCADE,
	UNIQUE (id_compasso, sequencia)
);

CREATE TABLE pausa (
	id SERIAL PRIMARY KEY,
	id_compasso INT NOT NULL,
	sequencia INT NOT NULL,
	mao INT NOT NULL CHECK (mao BETWEEN 0 AND 2),
	duracao REAL NOT NULL CHECK (duracao >= 0),
	CONSTRAINT fk_pausa_compasso FOREIGN KEY (id_compasso)
		REFERENCES compasso(id) ON DELETE CASCADE,
	UNIQUE (id_compasso, sequencia)
);

CREATE TABLE classificacao (
	id SERIAL PRIMARY KEY,
	id_partitura INT NOT NULL,
	categoria tipo_categoria NOT NULL,
	virtuosa BOOLEAN NOT NULL,
	pontos_alegre INT NOT NULL CHECK (pontos_alegre >= 0),
	pontos_triste INT NOT NULL CHECK (pontos_triste >= 0),
	pontos_terna INT NOT NULL CHECK (pontos_terna >= 0),
	pontos_dramatica INT NOT NULL CHECK (pontos_dramatica >= 0),
	pontos_majestosa INT NOT NULL CHECK (pontos_majestosa >= 0),
	modo_escala tipo_modo_escala,
	andamento REAL NOT NULL,
	forca REAL NOT NULL,
	notas_por_tempo REAL NOT NULL,
	registro_melodia REAL NOT NULL,
	registro_baixo REAL NOT NULL,
	intervalo REAL NOT NULL,
	CONSTRAINT fk_classificacao_partitura FOREIGN KEY (id_partitura)
		REFERENCES partitura(id) ON DELETE CASCADE
);
