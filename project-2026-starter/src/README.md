Baba Is You

 O Jogador controla o Baba um npc e tem de chegar a um objeto com a regra WIN
As regras do jogo sao frases formadas por blocos de palavras no mapa (por exemplo FLAG IS WIN ou BOX IS STOP). Empurrar estes blocos muda as regras durante o jogo.

Autores: Joao Pires e Martim Antunes

Como compilar e correr:
- Java JDK 25
1. Abrir a pasta do projeto e correr a classe pt.iscte.poo.game.Main


Comandos:
- O baba move-se com as setas nas direções cima, baixo, esquerda e direita
- Utiliza-se o R para reiniciar o nivel
- No topo da janela aparece o nivel, o numero de jogadas e o tempo de jogo.

Niveis:
    Os niveis estao em rooms/ e sao jogados por ordem, 
    de room0.txt ate room6.txt. 
    Quando o jogador ganha o ultimo nivel, 
    o jogo pede o nome, guarda o resultado em scorer.txt e mostra o top 10 dos melhores tempos.

O formato de um ficheiro nivel é composto por:
- na primeira linha a largura e altura do mapa ( ex: 21,15)
- seguem-se as linhas da grelha: X parede, x parede rachada, g relva, H buraco, espaco vazio e chao
- depois vem uma entidade por linha: nome,x,y (ex: box,6,5). O Baba pode ter direcao: baba,2,3,r

Se o ficheiro tiver um erro e lancada uma excecao  IllegalArgumentException e e mostrada uma mensagem de erro

Objetos do jogo:

- baba: personagem controlado pelo jogador
- flag: objeto que da a vitoria quando existe a regra FLAG IS WIN
- box e rock: objetos que se empurram, o comportamento depende das regras (move, stop, win)
- palavras (box, rock, flag, is, move, stop, win): formam as regras e podem ser empurradas
- bomb: acende quando o Baba a empurra e explode passado algum tempo. A explosao destroi todos os objetos e redor da bomba ( menos buracos)
- egg: depois de ser tocado comeca a eclodir e nasce um npc que segue o baba e mata-o de tocar
- ghost: move-se no sentido contrario ao baba e mata se o tocar
- acid: mata o baba e destroi pedras
- hole: mata o baba, uma caixa emppuradda tapa o buraco
- portal: teletransporta o objeto para outro portal, se a saida estiver livre
- wall: crackedwall, grass,dirt sao elementos fixos do mapa


Hierarquia principal:

- SimpleObject: classe base de todos os objetos
- StaticObject: objetos que nao se mexem, extende simpleObject
- WordObject: e base das palavras, implementa subjectObject e propertiesObject
- Pushalble: implementada pelos objetos que podem ser empurrados e collidable





Decisoes do grup:
- a flag so e objetivo quando a regra flag is win esta formadano mapa
- a rock so se move quando existea regra rock is move
- cada tipo de objeto so pode ter uma regra ativa de cada vez
- a pontuacao e guardada segundo esta formatacao : Jogador: nome | Jogadas: n | Tempo: t segundos


Limitacoes/ defeitos encontrados:
- se uma tecla estiver a ser carregada no momento em que o baba morre no acido, 
a janela de mensagem pode aparecer em branco