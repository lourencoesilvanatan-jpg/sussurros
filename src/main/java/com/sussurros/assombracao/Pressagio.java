package com.sussurros.assombracao;

/**
 * Pequenos acontecimentos que existem antes da fase 1 e nunca contam como evento do Diretor.
 * Eles não aumentam pressão, não alimentam obsessão e não treinam os pesos: só dão textura ao começo.
 */
enum Pressagio {
	PASSO_DISTANTE,
	ECO_TARDIO,
	ANIMAIS_VAZIO,
	ANIMAIS_JOGADOR,
	ANIMAIS_MOVIMENTO,
	CINZA_NO_RASTRO,
	LUZ_DISTANTE,
	RUIDO_NA_PAREDE,
	/**
	 * 0.9.0-alpha34: o som de caverna do próprio jogo, fora das condições do jogo (com luz acesa debaixo da terra;
	 * em casa, de noite). O jogador o conhece como "coisa do Minecraft" e não sabe dizer se foi o mod.
	 */
	CAVERNA_FORA_DE_HORA
}
