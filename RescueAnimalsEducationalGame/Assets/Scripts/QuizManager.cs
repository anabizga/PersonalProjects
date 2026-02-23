using System.Collections;
using System.Diagnostics;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

[System.Serializable]
public class Question
{
    public string question;
    public string[] answers;     // trebuie să aibă exact 3 elemente dacă ai 3 butoane
    public int correctIndex;     // 0..2
}

public class QuizManager : MonoBehaviour
{
    [Header("Quiz UI")]
    public GameObject quizPanel;
    public TextMeshProUGUI questionText;
    public Button[] answerButtons;

    [Header("Feedback UI")]
    public GameObject successPanel;
    public TextMeshProUGUI successText;
    public TextMeshProUGUI counterText;

    [Header("Player")]
    public MonoBehaviour playerController;

    [Header("Audio")]
    public AudioSource audioSource;
    public AudioClip correctSound;
    public AudioClip wrongSound;
    public AudioClip victorySound;

    [Header("Effects")]
    public ParticleSystem confettiPrefab;
    public AudioClip confettiSound;

    [Header("Final UI")]
    public GameObject finalPanel;
    public TextMeshProUGUI finalText;

    [Header("Counter")]
    public int totalAnimals = 5;

    // runtime state
    private Question[] questions;
    private int currentQuestionIndex = 0;
    private int correctAnswerIndex = 0;
    private bool answered = false;

    private int animalsSaved = 0;

    private QuizAnimal currentAnimal;

    void Start()
    {
        if (quizPanel != null) quizPanel.SetActive(false);
        if (successPanel != null) successPanel.SetActive(false);
        UpdateCounter();
    }

    public void OpenQuiz(QuizAnimal animal)
    {
        if (animal == null)
        {
            UnityEngine.Debug.LogWarning("OpenQuiz called with null animal.");
            return;
        }

        if (animal.questions == null || animal.questions.Length == 0)
        {
            UnityEngine.Debug.LogWarning($"Animal '{animal.name}' has no questions assigned!");
            return;
        }

        currentAnimal = animal;
        questions = animal.questions;

        currentQuestionIndex = 0;
        SetupQuestion();

        if (quizPanel != null) quizPanel.SetActive(true);
        if (successPanel != null) successPanel.SetActive(false);

        if (playerController != null)
            playerController.enabled = false;

        Cursor.lockState = CursorLockMode.None;
        Cursor.visible = true;
    }

    void SetupQuestion()
    {
        answered = false;

        if (questions == null || questions.Length == 0)
        {
            UnityEngine.Debug.LogWarning("SetupQuestion called but questions is empty.");
            return;
        }

        Question q = questions[currentQuestionIndex];
        if (questionText != null) questionText.text = q.question;

        int buttonCount = answerButtons != null ? answerButtons.Length : 0;

        for (int i = 0; i < buttonCount; i++)
        {
            var btn = answerButtons[i];
            if (btn == null) continue;

            var tmp = btn.GetComponentInChildren<TextMeshProUGUI>();
            if (tmp != null)
            {
                if (q.answers != null && i < q.answers.Length)
                    tmp.text = q.answers[i];
                else
                    tmp.text = "-";
            }

            btn.interactable = true;
            if (btn.image != null) btn.image.color = Color.white;
        }

        correctAnswerIndex = Mathf.Clamp(q.correctIndex, 0, Mathf.Max(0, buttonCount - 1));
    }

    public void CheckAnswer(int index)
    {
        if (answered) return;
        answered = true;

        foreach (Button btn in answerButtons)
            if (btn != null) btn.interactable = false;

        if (index == correctAnswerIndex)
        {
            if (audioSource && correctSound)
                audioSource.PlayOneShot(correctSound);

            if (answerButtons[index] != null && answerButtons[index].image != null)
                answerButtons[index].image.color = Color.green;

            StartCoroutine(CorrectAnswerFlow());
        }
        else
        {
            if (audioSource && wrongSound)
                audioSource.PlayOneShot(wrongSound);

            if (answerButtons[index] != null && answerButtons[index].image != null)
                answerButtons[index].image.color = Color.red;

            if (answerButtons[correctAnswerIndex] != null && answerButtons[correctAnswerIndex].image != null)
                answerButtons[correctAnswerIndex].image.color = Color.green;

            StartCoroutine(WrongAnswerFlow());
        }
    }

    void PlayConfetti(Vector3 position)
    {
        if (confettiPrefab != null)
        {
            ParticleSystem confetti = Instantiate(
                confettiPrefab,
                position,
                Quaternion.identity
            );

            Destroy(confetti.gameObject, 2f);
        }

        if (audioSource != null && confettiSound != null)
        {
            audioSource.PlayOneShot(confettiSound, 0.5f);
        }
    }

    IEnumerator CorrectAnswerFlow()
    {
        yield return new WaitForSeconds(1.5f);

        currentQuestionIndex++;

        if (questions != null && currentQuestionIndex < questions.Length)
        {
            SetupQuestion();
            yield break;
        }

        if (quizPanel != null) quizPanel.SetActive(false);

        if (successPanel != null)
        {
            string name = (currentAnimal != null && !string.IsNullOrEmpty(currentAnimal.animalName))
                ? currentAnimal.animalName
                : "animalul";

            if (successText != null)
                successText.text = $"Felicitări!\nAi salvat {name}!";

            successPanel.SetActive(true);
        }

        yield return new WaitForSeconds(2f);

        if (successPanel != null) successPanel.SetActive(false);

        if (currentAnimal != null)
        {
            PlayConfetti(currentAnimal.transform.position + Vector3.up * 1.2f);
            currentAnimal.gameObject.SetActive(false);
        }

        animalsSaved++;
        UpdateCounter();

        if (animalsSaved >= totalAnimals)
        {
            ShowFinalPanel();
            yield break;
        }

        ResumePlayer();

        currentQuestionIndex = 0;
        currentAnimal = null;
        questions = null;
    }

    IEnumerator WrongAnswerFlow()
    {
        yield return new WaitForSeconds(1.5f);

        currentQuestionIndex = 0;
        SetupQuestion();
    }

    void ResumePlayer()
    {
        if (playerController != null)
            playerController.enabled = true;

        Cursor.lockState = CursorLockMode.Locked;
        Cursor.visible = false;
    }

    void UpdateCounter()
    {
        if (counterText != null)
            counterText.text = $"Animale salvate: {animalsSaved}/{totalAnimals}";
    }

    void ShowFinalPanel()
    {
        if (finalPanel != null)
            finalPanel.SetActive(true);

        if (finalText != null)
            finalText.text = "Felicitări!\nAi salvat toate animalele!\nAi câștigat jocul!";

        if (audioSource != null && victorySound != null)
            audioSource.PlayOneShot(victorySound);

        if (playerController != null)
            playerController.enabled = false;

        Cursor.lockState = CursorLockMode.None;
        Cursor.visible = true;
    }

}
