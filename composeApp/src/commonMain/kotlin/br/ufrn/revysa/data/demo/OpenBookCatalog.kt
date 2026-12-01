package br.ufrn.revysa.data.demo

import br.ufrn.revysa.domain.model.Chapter
import br.ufrn.revysa.domain.model.ChapterSourceFormat
import br.ufrn.revysa.domain.model.StudyMaterial

private const val LAZY_CHAPTER_TEXT = "Conteúdo carregado da fonte oficial quando o capítulo é aberto."
private const val D2L_RAW_BASE = "https://raw.githubusercontent.com/d2l-ai/d2l-pt/ee8a9f0a88a4791f277a55e32cb6c83fd00a7cac/"

private fun d2lSource(path: String): String = D2L_RAW_BASE + path

internal val openBookDemoMaterials =
    listOf(
        StudyMaterial(
            id = "dive-into-deep-learning",
            title = "Dive into Deep Learning",
            subject = "Inteligência Artificial",
            description =
                "Livro aberto de Aston Zhang, Zachary C. Lipton, Mu Li e Alexander J. Smola. " +
                    "Fonte: https://pt.d2l.ai e https://github.com/d2l-ai/d2l-pt. " +
                    "Texto sob CC BY-SA 4.0 (https://creativecommons.org/licenses/by-sa/4.0/); " +
                    "conteúdo carregado da fonte oficial ao abrir cada capítulo e " +
                    "convertido para leitura no Revysa. " +
                    "O material original mistura trechos em português e inglês; exemplos de código seguem licença MIT.",
            chapters =
                listOf(
                    Chapter(
                        title = "Prefácio",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://pt.d2l.ai/chapter_preface/index.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Instalação",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://pt.d2l.ai/chapter_installation/index.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Notação",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://pt.d2l.ai/chapter_notation/index.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Introdução",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_introduction/index.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Preliminares",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_preliminaries/index.md"),
                                d2lSource("chapter_preliminaries/ndarray.md"),
                                d2lSource("chapter_preliminaries/pandas.md"),
                                d2lSource("chapter_preliminaries/linear-algebra.md"),
                                d2lSource("chapter_preliminaries/calculus.md"),
                                d2lSource("chapter_preliminaries/autograd.md"),
                                d2lSource("chapter_preliminaries/probability.md"),
                                d2lSource("chapter_preliminaries/lookup-api.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Redes Neurais Lineares",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_linear-networks/index.md"),
                                d2lSource("chapter_linear-networks/linear-regression.md"),
                                d2lSource("chapter_linear-networks/linear-regression-scratch.md"),
                                d2lSource("chapter_linear-networks/linear-regression-concise.md"),
                                d2lSource("chapter_linear-networks/softmax-regression.md"),
                                d2lSource("chapter_linear-networks/image-classification-dataset.md"),
                                d2lSource("chapter_linear-networks/softmax-regression-scratch.md"),
                                d2lSource("chapter_linear-networks/softmax-regression-concise.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Perceptrons Multicamada",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_multilayer-perceptrons/index.md"),
                                d2lSource("chapter_multilayer-perceptrons/mlp.md"),
                                d2lSource("chapter_multilayer-perceptrons/mlp-scratch.md"),
                                d2lSource("chapter_multilayer-perceptrons/mlp-concise.md"),
                                d2lSource("chapter_multilayer-perceptrons/underfit-overfit.md"),
                                d2lSource("chapter_multilayer-perceptrons/weight-decay.md"),
                                d2lSource("chapter_multilayer-perceptrons/dropout.md"),
                                d2lSource("chapter_multilayer-perceptrons/backprop.md"),
                                d2lSource("chapter_multilayer-perceptrons/numerical-stability-and-init.md"),
                                d2lSource("chapter_multilayer-perceptrons/environment.md"),
                                d2lSource("chapter_multilayer-perceptrons/kaggle-house-price.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Deep Learning Computacional",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_deep-learning-computation/index.md"),
                                d2lSource("chapter_deep-learning-computation/model-construction.md"),
                                d2lSource("chapter_deep-learning-computation/parameters.md"),
                                d2lSource("chapter_deep-learning-computation/deferred-init.md"),
                                d2lSource("chapter_deep-learning-computation/custom-layer.md"),
                                d2lSource("chapter_deep-learning-computation/read-write.md"),
                                d2lSource("chapter_deep-learning-computation/use-gpu.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Redes Neurais Convolucionais",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_convolutional-neural-networks/index.md"),
                                d2lSource("chapter_convolutional-neural-networks/why-conv.md"),
                                d2lSource("chapter_convolutional-neural-networks/conv-layer.md"),
                                d2lSource("chapter_convolutional-neural-networks/padding-and-strides.md"),
                                d2lSource("chapter_convolutional-neural-networks/channels.md"),
                                d2lSource("chapter_convolutional-neural-networks/pooling.md"),
                                d2lSource("chapter_convolutional-neural-networks/lenet.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Redes Neurais Convolucionais Modernas",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_convolutional-modern/index.md"),
                                d2lSource("chapter_convolutional-modern/alexnet.md"),
                                d2lSource("chapter_convolutional-modern/vgg.md"),
                                d2lSource("chapter_convolutional-modern/nin.md"),
                                d2lSource("chapter_convolutional-modern/googlenet.md"),
                                d2lSource("chapter_convolutional-modern/batch-norm.md"),
                                d2lSource("chapter_convolutional-modern/resnet.md"),
                                d2lSource("chapter_convolutional-modern/densenet.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Redes Neurais Recorrentes",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_recurrent-neural-networks/index.md"),
                                d2lSource("chapter_recurrent-neural-networks/sequence.md"),
                                d2lSource("chapter_recurrent-neural-networks/text-preprocessing.md"),
                                d2lSource("chapter_recurrent-neural-networks/language-models-and-dataset.md"),
                                d2lSource("chapter_recurrent-neural-networks/rnn.md"),
                                d2lSource("chapter_recurrent-neural-networks/rnn-scratch.md"),
                                d2lSource("chapter_recurrent-neural-networks/rnn-concise.md"),
                                d2lSource("chapter_recurrent-neural-networks/bptt.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Redes Neurais Recorrentes Modernas",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_recurrent-modern/index.md"),
                                d2lSource("chapter_recurrent-modern/gru.md"),
                                d2lSource("chapter_recurrent-modern/lstm.md"),
                                d2lSource("chapter_recurrent-modern/deep-rnn.md"),
                                d2lSource("chapter_recurrent-modern/bi-rnn.md"),
                                d2lSource("chapter_recurrent-modern/machine-translation-and-dataset.md"),
                                d2lSource("chapter_recurrent-modern/encoder-decoder.md"),
                                d2lSource("chapter_recurrent-modern/seq2seq.md"),
                                d2lSource("chapter_recurrent-modern/beam-search.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Mecanismos de Atenção",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_attention-mechanisms/index.md"),
                                d2lSource("chapter_attention-mechanisms/attention-cues.md"),
                                d2lSource("chapter_attention-mechanisms/nadaraya-waston.md"),
                                d2lSource("chapter_attention-mechanisms/attention-scoring-functions.md"),
                                d2lSource("chapter_attention-mechanisms/bahdanau-attention.md"),
                                d2lSource("chapter_attention-mechanisms/multihead-attention.md"),
                                d2lSource("chapter_attention-mechanisms/self-attention-and-positional-encoding.md"),
                                d2lSource("chapter_attention-mechanisms/transformer.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Algoritmos de Otimização",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_optimization/index.md"),
                                d2lSource("chapter_optimization/optimization-intro.md"),
                                d2lSource("chapter_optimization/convexity.md"),
                                d2lSource("chapter_optimization/gd.md"),
                                d2lSource("chapter_optimization/sgd.md"),
                                d2lSource("chapter_optimization/minibatch-sgd.md"),
                                d2lSource("chapter_optimization/momentum.md"),
                                d2lSource("chapter_optimization/adagrad.md"),
                                d2lSource("chapter_optimization/rmsprop.md"),
                                d2lSource("chapter_optimization/adadelta.md"),
                                d2lSource("chapter_optimization/adam.md"),
                                d2lSource("chapter_optimization/lr-scheduler.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Desempenho Computacional",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_computational-performance/index.md"),
                                d2lSource("chapter_computational-performance/hybridize.md"),
                                d2lSource("chapter_computational-performance/async-computation.md"),
                                d2lSource("chapter_computational-performance/auto-parallelism.md"),
                                d2lSource("chapter_computational-performance/hardware.md"),
                                d2lSource("chapter_computational-performance/multiple-gpus.md"),
                                d2lSource("chapter_computational-performance/multiple-gpus-concise.md"),
                                d2lSource("chapter_computational-performance/parameterserver.md"),
                                d2lSource("chapter_computational-performance/key-value.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Visão Computacional",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_computer-vision/index.md"),
                                d2lSource("chapter_computer-vision/image-augmentation.md"),
                                d2lSource("chapter_computer-vision/fine-tuning.md"),
                                d2lSource("chapter_computer-vision/bounding-box.md"),
                                d2lSource("chapter_computer-vision/anchor.md"),
                                d2lSource("chapter_computer-vision/multiscale-object-detection.md"),
                                d2lSource("chapter_computer-vision/object-detection-dataset.md"),
                                d2lSource("chapter_computer-vision/ssd.md"),
                                d2lSource("chapter_computer-vision/rcnn.md"),
                                d2lSource("chapter_computer-vision/semantic-segmentation-and-dataset.md"),
                                d2lSource("chapter_computer-vision/transposed-conv.md"),
                                d2lSource("chapter_computer-vision/fcn.md"),
                                d2lSource("chapter_computer-vision/neural-style.md"),
                                d2lSource("chapter_computer-vision/kaggle-cifar10.md"),
                                d2lSource("chapter_computer-vision/kaggle-dog.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Processamento de Linguagem Natural: Pré-treinamento",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_natural-language-processing-pretraining/index.md"),
                                d2lSource("chapter_natural-language-processing-pretraining/word2vec.md"),
                                d2lSource("chapter_natural-language-processing-pretraining/approx-training.md"),
                                d2lSource("chapter_natural-language-processing-pretraining/word-embedding-dataset.md"),
                                d2lSource("chapter_natural-language-processing-pretraining/word2vec-pretraining.md"),
                                d2lSource("chapter_natural-language-processing-pretraining/glove.md"),
                                d2lSource("chapter_natural-language-processing-pretraining/subword-embedding.md"),
                                d2lSource("chapter_natural-language-processing-pretraining/similarity-analogy.md"),
                                d2lSource("chapter_natural-language-processing-pretraining/bert.md"),
                                d2lSource("chapter_natural-language-processing-pretraining/bert-dataset.md"),
                                d2lSource("chapter_natural-language-processing-pretraining/bert-pretraining.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Processamento de Linguagem Natural: Aplicações",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_natural-language-processing-applications/index.md"),
                                d2lSource("chapter_natural-language-processing-applications/sentiment-analysis-and-dataset.md"),
                                d2lSource("chapter_natural-language-processing-applications/sentiment-analysis-rnn.md"),
                                d2lSource("chapter_natural-language-processing-applications/sentiment-analysis-cnn.md"),
                                d2lSource("chapter_natural-language-processing-applications/natural-language-inference-and-dataset.md"),
                                d2lSource("chapter_natural-language-processing-applications/natural-language-inference-attention.md"),
                                d2lSource("chapter_natural-language-processing-applications/finetuning-bert.md"),
                                d2lSource("chapter_natural-language-processing-applications/natural-language-inference-bert.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Sistemas de Recomendação",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_recommender-systems/index.md"),
                                d2lSource("chapter_recommender-systems/recsys-intro.md"),
                                d2lSource("chapter_recommender-systems/movielens.md"),
                                d2lSource("chapter_recommender-systems/mf.md"),
                                d2lSource("chapter_recommender-systems/autorec.md"),
                                d2lSource("chapter_recommender-systems/ranking.md"),
                                d2lSource("chapter_recommender-systems/neumf.md"),
                                d2lSource("chapter_recommender-systems/seqrec.md"),
                                d2lSource("chapter_recommender-systems/ctr.md"),
                                d2lSource("chapter_recommender-systems/fm.md"),
                                d2lSource("chapter_recommender-systems/deepfm.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Redes Adversariais Generativas",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_generative-adversarial-networks/index.md"),
                                d2lSource("chapter_generative-adversarial-networks/gan.md"),
                                d2lSource("chapter_generative-adversarial-networks/dcgan.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Apêndice: Matemática para Deep Learning",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/index.md"),
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/geometry-linear-algebraic-ops.md"),
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/eigendecomposition.md"),
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/single-variable-calculus.md"),
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/multivariable-calculus.md"),
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/integral-calculus.md"),
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/random-variables.md"),
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/maximum-likelihood.md"),
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/distributions.md"),
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/naive-bayes.md"),
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/statistics.md"),
                                d2lSource("chapter_appendix-mathematics-for-deep-learning/information-theory.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Apêndice: Ferramentas para Deep Learning",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                d2lSource("chapter_appendix-tools-for-deep-learning/index.md"),
                                d2lSource("chapter_appendix-tools-for-deep-learning/jupyter.md"),
                                d2lSource("chapter_appendix-tools-for-deep-learning/sagemaker.md"),
                                d2lSource("chapter_appendix-tools-for-deep-learning/aws.md"),
                                d2lSource("chapter_appendix-tools-for-deep-learning/colab.md"),
                                d2lSource("chapter_appendix-tools-for-deep-learning/selecting-servers-gpus.md"),
                                d2lSource("chapter_appendix-tools-for-deep-learning/contributing.md"),
                                d2lSource("chapter_appendix-tools-for-deep-learning/d2l.md"),
                            ),
                        sourceFormat = ChapterSourceFormat.MARKDOWN,
                    ),
                    Chapter(
                        title = "Referências",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://pt.d2l.ai/chapter_references/zreferences.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                ),
            question = "Para que serve o conjunto de validação durante o treinamento?",
            answers =
                listOf(
                    "Acompanhar o desempenho do modelo em dados separados",
                    "Aumentar o número de parâmetros",
                    "Substituir os dados de treinamento",
                ),
        ),
        StudyMaterial(
            id = "introducao-ciencia-dados",
            title = "Introdução à Ciência de Dados",
            subject = "Ciência de Dados",
            description =
                "Autoria: Prof. Dr. Jodavid Ferreira. " +
                    "Fonte oficial: https://jodavid.github.io/book_introducao_ds/index.html. " +
                    "Conteúdo online sob CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/). " +
                    "Cada página é carregada quando aberta e convertida para leitura no Revysa; " +
                    "figuras podem aparecer apenas por descrição textual. A edição PDF vendida separadamente não é redistribuída.",
            chapters =
                listOf(
                    Chapter(
                        title = "Prefácio e apresentação",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/index.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Conceitos de Ciência de Dados",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/01_intro_ciencia_dados.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Introdução à Inteligência Artificial",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/02_intro_ia.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Introdução à Linguagem R",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/03_intro_r.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Introdução à Linguagem Python",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/04_intro_python.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Controle de Versão com Git e GitHub",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/05_git_github.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Documentos Dinâmicos com Markdown e RMarkdown",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/06_markdown_rmarkdown.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Visualização de Dados com ggplot2",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/07_ggplot2.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Análise Exploratória de Dados com Python",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/08_aed_python.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Storytelling com Dados",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/09_storytelling.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Aprendizado de Máquina e o Processo de Modelagem",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/10_intro_ml.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Classificação com Árvores de Decisão",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/11_arvore_decisao.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Classificação com Floresta Aleatória",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/12_floresta_aleatoria.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Classificação com k-Vizinhos Mais Próximos (k-NN)",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/13_knn.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Classificação com Máquinas de Vetores de Suporte (SVM)",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/14_svm.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Modelos de Regressão",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/15_modelos_regressao.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Agrupamento com K-Means",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/16_kmeans.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Caderno de Exercícios Práticos",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/17_listas_exercicios.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                    Chapter(
                        title = "Referências Bibliográficas",
                        text = LAZY_CHAPTER_TEXT,
                        keyIdea = "",
                        sourceUrls =
                            listOf(
                                "https://jodavid.github.io/book_introducao_ds/references.html",
                            ),
                        sourceFormat = ChapterSourceFormat.HTML,
                    ),
                ),
            question = "O que a exploração inicial dos dados ajuda a identificar?",
            answers =
                listOf(
                    "Padrões, problemas e características relevantes",
                    "Que toda associação é causal",
                    "Que não é necessário definir uma pergunta",
                ),
        ),
    )
