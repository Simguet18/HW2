package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        String[] tempVocab = new String[MAX_VOCABULARY_SIZE];   //new long array
        int count = 0;                                          //word count
        File file = new File(fileName);
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;

        while ((line = reader.readLine()) != null) {        //reading the file
            String[] tokens = line.trim().split("\\s+"); 

            for (String token : tokens){                    //inserting words into array
                token = normalizeWord(token);
                if (token != null && findIndex(tempVocab, token)==ELEMENT_NOT_FOUND){
                   tempVocab[count] = token;
                   count ++;
                }
                if (count == MAX_VOCABULARY_SIZE){
                    reader.close();
                    return tempVocab;
                }
            }
    
        }

    reader.close();
    String [] finalArray = new String[count];
    for (int i = 0; i< count; i++){

        finalArray[i] = tempVocab[i];

    }
        return finalArray;

    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int n = vocabulary.length;
        int [][] counts = new int[n][n];
        File file = new File(fileName);
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;

        while ((line = reader.readLine()) != null) {        //reading the file
            String[] tokens = line.trim().split("\\s+"); 
            int prev = ELEMENT_NOT_FOUND; //no previous word yet on this line

            for(String token : tokens){
                token = normalizeWord(token);
                int cur = findIndex(vocabulary, token);
                if (prev != ELEMENT_NOT_FOUND && cur != ELEMENT_NOT_FOUND){
                    counts[prev][cur]++;
                }
                prev = cur;
            }

        }
        reader.close();
        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        
        //.voc file
        BufferedWriter vocWriter = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX));
        //Header
        vocWriter.write(mVocabulary.length + " words");
        vocWriter.newLine();
        
        //one line: index and word
        for(int i=0; i< mVocabulary.length; i++){
            vocWriter.write(i + "," + mVocabulary[i]);
            vocWriter.newLine();
        }
        vocWriter.close();

        //.counts file
        BufferedWriter countsWriter = new BufferedWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX));

        //Every non zero pair
        for (int i=0; i<mBigramCounts.length; i++){             //Rows
            for (int j=0;j<mBigramCounts[i].length; j++){       //Columns of row i
                if(mBigramCounts[i][j] != 0){
                    countsWriter.write(i + "," + j + ":" + mBigramCounts[i][j]);
                    countsWriter.newLine();
                }
            }
        }
        countsWriter.close();

    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
       String vocFile = fileName + VOC_FILE_SUFFIX;
       String countsFile = fileName + COUNTS_FILE_SUFFIX;

       BufferedReader vocReader = new BufferedReader(new FileReader(vocFile));
       String header = vocReader.readLine();
       String[] tokens = header.trim().split("\\s+");
       int n =  Integer.parseInt(tokens[0]);
       String [] newVocab = new String[n];

       String line;
       while ((line = vocReader.readLine()) != null){
            String[] parts = line.split(",",2);
            int index = Integer.parseInt(parts[0]);
            String word = parts[1];
            newVocab[index] = word;
       }
       vocReader.close();

       BufferedReader countsReader = new BufferedReader(new FileReader(countsFile));
       int[][] newCounts = new int[n][n];
       
       String data;
       while ((data = countsReader.readLine()) != null){
            String[] datas = data.split(":");
            String[] indexes = datas[0].split(",");
            int i = Integer.parseInt(indexes[0]);
            int j = Integer.parseInt(indexes[1]);
            int count = Integer.parseInt(datas[1]);
            newCounts[i][j] = count;
       }
       countsReader.close();

       mVocabulary = newVocab;
       mBigramCounts = newCounts;


    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
       
        if (sentence.isEmpty()){
            return true;
        }

        String[] words = sentence.split(" ");

        if (words.length==1){
            return getWordIndex(words[0]) != ELEMENT_NOT_FOUND;
        }

        for (int i=0; i<words.length-1; i++){
            if (getBigramCount(words[i], words[i+1])==0){
                return false;
            }
        }

        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
